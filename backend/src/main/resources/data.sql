-- Insertar 5 productos tipo PROTEIN
INSERT INTO product (
    id, type, name, description, brand, price, is_vegan, is_national, flavour, is_isolate
) VALUES
(
    gen_random_uuid(), 'protein', 'Whey Gold Standard', 'Proteína de suero premium',
    'Brand1', 29.99, false, false, 'Chocolate', false
),
(
    gen_random_uuid(), 'protein', 'Impact Whey Protein', 'Alta calidad y buen precio',
    'Brand1', 19.99, false, false, 'Vanilla', false
),
(
    gen_random_uuid(), 'protein', 'Vegan Protein Blend', 'Proteína vegetal completa',
    'Brand2', 24.99, true, false, 'Chocolate', false
),
(
    gen_random_uuid(), 'protein', 'ISO100 Hydrolyzed', 'Aislado hidrolizado rápido',
    'Brand2', 39.99, false, false, 'Cookies & Cream', true
),
(
    gen_random_uuid(), 'protein', 'Clear Whey Isolate', 'Proteína ligera tipo refresco',
    'Brand3', 34.99, false, false, 'Lemonade', true
);

-- =========================
-- PRODUCTOS VITAMINA (5)
-- =========================
INSERT INTO product (
    id, type, name, description, brand, price, is_vegan, is_national
) VALUES
(
    gen_random_uuid(), 'vitamin', 'Vitamin C 1000mg', 'Refuerzo del sistema inmune',
    'Brand1', 9.99, true, true
),
(
    gen_random_uuid(), 'vitamin', 'Multivitamin Complex', 'Multivitamínico diario completo',
    'Brand2', 14.99, true, false
),
(
    gen_random_uuid(), 'vitamin', 'Vitamin D3', 'Soporte para huesos y sistema inmune',
    'Brand3', 12.50, false, true
),
(
    gen_random_uuid(), 'vitamin', 'Magnesium + B6', 'Energía y recuperación muscular',
    'Brand1', 11.99, true, false
),
(
    gen_random_uuid(), 'vitamin', 'Omega 3 Capsules', 'Salud cardiovascular y cerebral',
    'Brand2', 16.99, false, false
);

-- =========================
-- HOODIES (5)
-- =========================
INSERT INTO clothes (
    id, type, name, description, brand, material, price, size, has_hoodie, has_pockets
) VALUES
(
    gen_random_uuid(), 'hoodie', 'Classic Black Hoodie', 'Sudadera básica negra',
    'Brand1', 'COTTON', 39.99, 'M', true, true
),
(
    gen_random_uuid(), 'hoodie', 'Oversized Grey Hoodie', 'Hoodie oversize estilo urbano',
    'Brand2', 'COTTON', 49.99, 'L', true, true
),
(
    gen_random_uuid(), 'hoodie', 'Sport Zip Hoodie', 'Sudadera con cremallera deportiva',
    'Brand3', 'POLYESTER', 44.99, 'M', true, true
),
(
    gen_random_uuid(), 'hoodie', 'Light Summer Hoodie', 'Hoodie ligera para verano',
    'Brand1', 'COTTON', 34.99, 'S', true, false
),
(
    gen_random_uuid(), 'hoodie', 'Premium Street Hoodie', 'Hoodie premium estilo streetwear',
    'Brand2', 'BLEND', 59.99, 'XL', true, true
);

-- =========================
-- TSHIRTS (5)
-- =========================
INSERT INTO clothes (
    id, type, name, description, brand, material, price, size, collar
) VALUES
(
    gen_random_uuid(), 'tshirt', 'Basic White T-Shirt', 'Camiseta básica blanca',
    'Brand1', 'COTTON', 14.99, 'M', 'ROUND'
),
(
    gen_random_uuid(), 'tshirt', 'Black Street Tee', 'Camiseta estilo streetwear negra',
    'Brand2', 'COTTON', 19.99, 'L', 'ROUND'
),
(
    gen_random_uuid(), 'tshirt', 'Sport Dry Fit Tee', 'Camiseta deportiva transpirable',
    'Brand3', 'POLYESTER', 24.99, 'M', 'V_NECK'
),
(
    gen_random_uuid(), 'tshirt', 'Oversized Graphic Tee', 'Camiseta oversize con diseño',
    'Brand2', 'BLEND', 22.99, 'XL', 'ROUND'
),
(
    gen_random_uuid(), 'tshirt', 'Premium Fit Tee', 'Camiseta ajustada premium',
    'Brand1', 'COTTON', 29.99, 'S', 'POLO'
);

-- =========================
-- TROUSERS (5)
-- =========================
INSERT INTO clothes (
    id, type, name, description, brand, material, price, size, is_buggy, is_short
) VALUES
(
    gen_random_uuid(), 'trouser', 'Classic Jeans', 'Vaqueros clásicos azules',
    'Brand1', 'COTTON', 39.99, 'M', false, false
),
(
    gen_random_uuid(), 'trouser', 'Slim Fit Chinos', 'Pantalón chino ajustado',
    'Brand2', 'COTTON', 34.99, 'L', false, false
),
(
    gen_random_uuid(), 'trouser', 'Cargo Pants', 'Pantalón cargo con bolsillos',
    'Brand3', 'COTTON', 44.99, 'XL', true, false
),
(
    gen_random_uuid(), 'trouser', 'Short Sports Pants', 'Pantalón corto deportivo',
    'Brand2', 'POLYESTER', 19.99, 'M', false, true
),
(
    gen_random_uuid(), 'trouser', 'Baggy Street Pants', 'Pantalón baggy estilo urbano',
    'Brand1', 'COTTON', 49.99, 'L', true, false
);

-- =========================
-- PRODUCT CHARACTERISTICS
-- =========================
INSERT INTO product_characteristics (product_id, characteristics)
SELECT id, 'High protein content'    FROM product WHERE name = 'Whey Gold Standard'
UNION ALL
SELECT id, 'Fast absorption'         FROM product WHERE name = 'Whey Gold Standard'
UNION ALL
SELECT id, 'Low sugar'               FROM product WHERE name = 'Impact Whey Protein'
UNION ALL
SELECT id, 'Budget friendly'         FROM product WHERE name = 'Impact Whey Protein'
UNION ALL
SELECT id, 'Plant based'             FROM product WHERE name = 'Vegan Protein Blend'
UNION ALL
SELECT id, 'Lactose free'            FROM product WHERE name = 'Vegan Protein Blend'
UNION ALL
SELECT id, 'Ultra-pure isolate'      FROM product WHERE name = 'ISO100 Hydrolyzed'
UNION ALL
SELECT id, 'Zero lactose'            FROM product WHERE name = 'ISO100 Hydrolyzed'
UNION ALL
SELECT id, 'Light and refreshing'    FROM product WHERE name = 'Clear Whey Isolate';

-- =========================
-- CLOTHES CHARACTERISTICS
-- =========================
INSERT INTO clothes_characteristics (clothes_id, characteristics)
SELECT id, 'Warm'                    FROM clothes WHERE name = 'Classic Black Hoodie'
UNION ALL
SELECT id, 'Unisex fit'              FROM clothes WHERE name = 'Classic Black Hoodie'
UNION ALL
SELECT id, 'Oversized cut'           FROM clothes WHERE name = 'Oversized Grey Hoodie'
UNION ALL
SELECT id, 'Urban style'             FROM clothes WHERE name = 'Oversized Grey Hoodie'
UNION ALL
SELECT id, 'Moisture wicking'        FROM clothes WHERE name = 'Sport Zip Hoodie'
UNION ALL
SELECT id, 'Breathable'              FROM clothes WHERE name = 'Sport Dry Fit Tee'
UNION ALL
SELECT id, 'Stretchy'                FROM clothes WHERE name = 'Cargo Pants'
UNION ALL
SELECT id, 'Multiple pockets'        FROM clothes WHERE name = 'Cargo Pants';

-- =========================
-- ORDERS (6) + ORDER ITEMS
-- Fixed UUIDs so order_item rows can reference their parent.
-- =========================
INSERT INTO customer_order (id, cart_id, total_amount, status, created_at) VALUES
('11111111-1111-1111-1111-111111111111'::uuid, gen_random_uuid(), 39.98,  'PROCESSED', NOW() - INTERVAL '10 days'),
('22222222-2222-2222-2222-222222222222'::uuid, gen_random_uuid(), 79.97,  'PROCESSED', NOW() - INTERVAL '7 days'),
('33333333-3333-3333-3333-333333333333'::uuid, gen_random_uuid(), 39.99,  'PENDING',   NOW() - INTERVAL '3 days'),
('44444444-4444-4444-4444-444444444444'::uuid, gen_random_uuid(), 104.98, 'FAILED',    NOW() - INTERVAL '2 days'),
('55555555-5555-5555-5555-555555555555'::uuid, gen_random_uuid(), 104.95, 'PROCESSED', NOW() - INTERVAL '1 day'),
('66666666-6666-6666-6666-666666666666'::uuid, gen_random_uuid(), 34.99,  'PENDING',   NOW());

INSERT INTO order_item (id, order_id, item_id, item_type, quantity, unit_price)
-- Order 1: 1x Whey Gold Standard + 1x Vitamin C 1000mg
SELECT gen_random_uuid(), '11111111-1111-1111-1111-111111111111'::uuid, id, 'PROTEIN', 1, price FROM product WHERE name = 'Whey Gold Standard'
UNION ALL
SELECT gen_random_uuid(), '11111111-1111-1111-1111-111111111111'::uuid, id, 'VITAMIN', 1, price FROM product WHERE name = 'Vitamin C 1000mg'
-- Order 2: 2x Impact Whey Protein + 1x Classic Black Hoodie
UNION ALL
SELECT gen_random_uuid(), '22222222-2222-2222-2222-222222222222'::uuid, id, 'PROTEIN', 2, price FROM product WHERE name = 'Impact Whey Protein'
UNION ALL
SELECT gen_random_uuid(), '22222222-2222-2222-2222-222222222222'::uuid, id, 'HOODIE',  1, price FROM clothes WHERE name = 'Classic Black Hoodie'
-- Order 3: 1x ISO100 Hydrolyzed
UNION ALL
SELECT gen_random_uuid(), '33333333-3333-3333-3333-333333333333'::uuid, id, 'PROTEIN', 1, price FROM product WHERE name = 'ISO100 Hydrolyzed'
-- Order 4: 1x Premium Street Hoodie + 1x Cargo Pants
UNION ALL
SELECT gen_random_uuid(), '44444444-4444-4444-4444-444444444444'::uuid, id, 'HOODIE',  1, price FROM clothes WHERE name = 'Premium Street Hoodie'
UNION ALL
SELECT gen_random_uuid(), '44444444-4444-4444-4444-444444444444'::uuid, id, 'TROUSER', 1, price FROM clothes WHERE name = 'Cargo Pants'
-- Order 5: 3x Vegan Protein Blend + 2x Basic White T-Shirt
UNION ALL
SELECT gen_random_uuid(), '55555555-5555-5555-5555-555555555555'::uuid, id, 'PROTEIN', 3, price FROM product WHERE name = 'Vegan Protein Blend'
UNION ALL
SELECT gen_random_uuid(), '55555555-5555-5555-5555-555555555555'::uuid, id, 'TSHIRT',  2, price FROM clothes WHERE name = 'Basic White T-Shirt'
-- Order 6: 1x Clear Whey Isolate
UNION ALL
SELECT gen_random_uuid(), '66666666-6666-6666-6666-666666666666'::uuid, id, 'PROTEIN', 1, price FROM product WHERE name = 'Clear Whey Isolate';
