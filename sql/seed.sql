-- Optional sample data for manual / integration checks (e.g. VIP history by DNI + month).
-- Run after schema.sql. Uses fixed UUIDs for reproducibility.

INSERT INTO purchases (id, dni, finalized_at, subtotal_raw, total_amount) VALUES
    ('10000000-0000-4000-8000-000000000001', '99911111', TIMESTAMP '2026-05-05 12:00:00', 3000, 3000),
    ('10000000-0000-4000-8000-000000000002', '99911111', TIMESTAMP '2026-05-10 15:00:00', 2500, 2500);

-- Example OPEN cart with one line (cart_id set, purchase_id NULL)
INSERT INTO carts (id, dni, is_special, created_at, status) VALUES
    ('20000000-0000-4000-8000-000000000001', '30123456', FALSE, TIMESTAMP '2026-05-11 10:00:00', 'OPEN');

INSERT INTO "line-item" (id, cart_id, purchase_id, product_code, quantity, unit_price) VALUES
    ('30000000-0000-4000-8000-000000000001', '20000000-0000-4000-8000-000000000001', NULL, 'SKU-DEMO', 2, 150.0);
