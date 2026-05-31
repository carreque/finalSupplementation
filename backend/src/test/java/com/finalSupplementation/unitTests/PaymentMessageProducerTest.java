package com.finalSupplementation.unitTests;

import com.finalSupplementation.services.PaymentMessageProducer;
import com.finalSupplementation.utils.dto.CartItemTO;
import com.finalSupplementation.utils.dto.PaymentMessage;
import com.finalSupplementation.utils.enums.ItemType;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import software.amazon.awssdk.services.sqs.model.SqsException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentMessageProducerTest {

    private SqsClient sqsClient;
    private PaymentMessageProducer producer;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/payment-queue";

    @BeforeEach
    void setup() {
        sqsClient = mock(SqsClient.class);
        producer = new PaymentMessageProducer(sqsClient, QUEUE_URL, new SimpleMeterRegistry());
    }

    @Test
    void testPublishSerializesAndSendsMessage() {
        UUID orderId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        CartItemTO item = new CartItemTO(UUID.randomUUID(), UUID.randomUUID(), ItemType.PROTEIN, 2);
        PaymentMessage message = new PaymentMessage(orderId, cartId, List.of(item), Instant.now());

        when(sqsClient.sendMessage(any(SendMessageRequest.class))).thenReturn(SendMessageResponse.builder().build());

        producer.publish(message);

        verify(sqsClient).sendMessage(argThat((SendMessageRequest req) ->
                req.queueUrl().equals(QUEUE_URL)
                        && req.messageBody().contains(cartId.toString())
                        && req.messageBody().contains(orderId.toString())
                        && cartId.toString().equals(req.messageGroupId())
        ));
    }

    @Test
    void testPublishThrowsWhenSqsFails() {
        PaymentMessage message = new PaymentMessage(UUID.randomUUID(), UUID.randomUUID(), List.of(), Instant.now());

        when(sqsClient.sendMessage(any(SendMessageRequest.class))).thenThrow(SqsException.builder().message("SQS error").build());

        assertThrows(RuntimeException.class, () -> producer.publish(message));
    }
}
