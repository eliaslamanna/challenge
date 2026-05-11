-- Schema aligned with JPA entities (Hibernate ddl-auto equivalent).
-- Tested against H2 (project default). Table "line-item" is quoted because of the hyphen.

DROP TABLE IF EXISTS "line-item";
DROP TABLE IF EXISTS purchases;
DROP TABLE IF EXISTS carts;

CREATE TABLE carts (
    id           VARCHAR(36)  NOT NULL PRIMARY KEY,
    dni          VARCHAR(32)  NOT NULL,
    is_special   BOOLEAN      NOT NULL,
    created_at   TIMESTAMP(6) NOT NULL,
    status       VARCHAR(16)  NOT NULL
);

CREATE TABLE purchases (
    id             VARCHAR(36)  NOT NULL PRIMARY KEY,
    dni            VARCHAR(32)  NOT NULL,
    finalized_at   TIMESTAMP(6) NOT NULL,
    subtotal_raw   DOUBLE       NOT NULL,
    total_amount   DOUBLE       NOT NULL
);

CREATE TABLE "line-item" (
    id            VARCHAR(36) NOT NULL PRIMARY KEY,
    cart_id       VARCHAR(36),
    purchase_id   VARCHAR(36),
    product_code  VARCHAR(64) NOT NULL,
    quantity      INTEGER     NOT NULL,
    unit_price    REAL        NOT NULL,
    CONSTRAINT fk_line_item_cart FOREIGN KEY (cart_id) REFERENCES carts (id),
    CONSTRAINT fk_line_item_purchase FOREIGN KEY (purchase_id) REFERENCES purchases (id)
);

CREATE INDEX idx_purchases_dni_finalized ON purchases (dni, finalized_at);
CREATE INDEX idx_line_item_cart ON "line-item" (cart_id);
CREATE INDEX idx_line_item_purchase ON "line-item" (purchase_id);
