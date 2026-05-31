import json
import logging
import os
import random

import boto3
import psycopg2

logger = logging.getLogger()
logger.setLevel(logging.INFO)

rdsClient = boto3.client("rds")

SIM_FAILURE_RATE = float(os.environ.get("SIM_FAILURE_RATE", "0.05"))
PRICE_EPSILON = 0.01

# itemType -> table holding (id, price)
ITEM_TABLES = {
    "PROTEIN": ("product", "protein"),
    "VITAMIN": ("product", "vitamin"),
    "HOODIE":  ("clothes", "hoodie"),
    "TSHIRT":  ("clothes", "tshirt"),
    "TROUSER": ("clothes", "trouser"),
  }


def handler(event, context):
    conn = _get_connection()
    failures = []
    try:
        for record in event["Records"]:
            try:
                with conn:
                    _process_record(conn, record)
            except Exception:
                # Transient/unexpected. Let SQS redeliver this message only.
                logger.exception("transient failure on messageId=%s", record.get("messageId"))
                failures.append({"itemIdentifier": record["messageId"]})
    finally:
        conn.close()

    return {"batchItemFailures": failures}


def dlq_handler(event, context):
    """Final-stop consumer wired to the DLQ. Marks the order FAILED so the
    frontend's PENDING state resolves once SQS retries are exhausted."""
    conn = _get_connection()
    try:
        for record in event["Records"]:
            body = json.loads(record["body"])
            order_id = body.get("orderId")
            if not order_id:
                logger.error("DLQ record without orderId: %s", record.get("messageId"))
                continue
            with conn, conn.cursor() as cur:
                _mark(cur, order_id, "FAILED", reason="retries exhausted (DLQ)")
    finally:
        conn.close()


def _process_record(conn, record):
    body = json.loads(record["body"])
    order_id = body["orderId"]
    items = body["items"]  # [{itemId, itemType, quantity}, ...]

    with conn.cursor() as cur:
        # 1. Idempotency guard + row lock
        cur.execute(
            "SELECT status, total_amount FROM customer_order WHERE id = %s FOR UPDATE",
            (order_id,),
        )
        row = cur.fetchone()
        if row is None:
            # Genuinely wrong — let it go to DLQ.
            raise ValueError(f"order not found: {order_id}")

        status, snapshot_total = row
        if status != "PENDING":
            logger.info("order %s already settled (%s), skipping", order_id, status)
            return

        # 2. Existence + type match (also returns prices for step 3).
        prices = _resolve_item_prices(cur, items)
        if prices is None:
            _mark(cur, order_id, "FAILED", reason="unknown item / type mismatch")
            return

        # 3. Recompute total against current DB prices.
        recomputed = round(sum(prices[i["itemId"]] * i["quantity"] for i in items), 2)
        if abs(float(snapshot_total) - recomputed) > PRICE_EPSILON:
            _mark(
                cur, order_id, "FAILED",
                reason=f"total mismatch (snapshot={snapshot_total} recomputed={recomputed})",
            )
            return

        # 4. Simulated payment outcome.
        if random.random() < SIM_FAILURE_RATE:
            _mark(cur, order_id, "FAILED", reason="payment declined (simulated)")
            return

        # 5. Settle.
        _mark(cur, order_id, "PROCESSED")


def _resolve_item_prices(cur, items):
    """Return {itemId: price} if every item resolves in the table indicated by
    its itemType and matches that type's discriminator. Returns None on any
    miss or unknown itemType."""
    by_group = {}
    for item in items:
        item_type = item.get("itemType", "").upper()
        mapping = ITEM_TABLES.get(item_type)
        if mapping is None:
            logger.warning("unknown itemType: %s", item_type)
            return None
        by_group.setdefault(mapping, []).append(item["itemId"])

    prices = {}
    for (table, discriminator), ids in by_group.items():
        cur.execute(
            # table/discriminator come from the allow-list above; ids are bound.
            # id is a uuid column, so cast the text[] param to uuid[].
            f"SELECT id, price FROM {table} WHERE type = %s AND id = ANY(%s::uuid[])",  # nosec
            (discriminator, ids),
        )
        rows = cur.fetchall()
        if len(rows) != len(set(ids)):
            return None
        for item_id, price in rows:
            prices[str(item_id)] = float(price)

    # Belt-and-braces: every input id was resolved.
    for item in items:
        if str(item["itemId"]) not in prices:
            return None
    return prices


def _mark(cur, order_id, status, reason=None):
    cur.execute(
        "UPDATE customer_order SET status = %s WHERE id = %s AND status = 'PENDING'",
        (status, order_id),
    )
    if reason:
        logger.info("order %s -> %s: %s", order_id, status, reason)


def _get_connection():
    host = os.environ["DB_HOST"]
    dbname = os.environ["DB_NAME"]
    username = os.environ["DB_USERNAME"]
    port = int(os.environ.get("DB_PORT", 5432))

    token = rdsClient.generate_db_auth_token(
        DBHostname=host,
        Port=port,
        DBUsername=username,
    )

    return psycopg2.connect(
        host=host,
        port=port,
        dbname=dbname,
        user=username,
        password=token,
        sslmode="require",
    )
