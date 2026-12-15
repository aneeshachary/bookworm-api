-- V4: Coupons, orders, order items, payments
CREATE TABLE coupons (
    id              VARCHAR(36)   PRIMARY KEY,
    code            VARCHAR(50)   NOT NULL UNIQUE,
    discount_amount NUMERIC(10,2) NOT NULL,
    active          BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
    id                 VARCHAR(36)   PRIMARY KEY,
    user_id            VARCHAR(36)   NOT NULL REFERENCES users(id),
    status             VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                           CHECK (status IN ('PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED')),
    address_id         VARCHAR(36)   REFERENCES addresses(id),
    subtotal           NUMERIC(10,2) NOT NULL,
    tax                NUMERIC(10,2) NOT NULL,
    delivery_charges   NUMERIC(10,2) NOT NULL,
    discount           NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_amount       NUMERIC(10,2) NOT NULL,
    currency           CHAR(3)       NOT NULL DEFAULT 'INR',
    coupon_applied     VARCHAR(50),
    payment_session_id VARCHAR(36)   UNIQUE,
    created_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_user_id    ON orders(user_id);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);

CREATE TABLE order_items (
    id           VARCHAR(36)   PRIMARY KEY,
    order_id     VARCHAR(36)   NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    book_id      VARCHAR(36)   NOT NULL REFERENCES books(id),
    quantity     INTEGER       NOT NULL CHECK (quantity > 0),
    unit_price   NUMERIC(10,2) NOT NULL,
    delivery_date DATE
);

CREATE INDEX idx_order_items_order_id ON order_items(order_id);

CREATE TABLE payments (
    id             VARCHAR(36)   PRIMARY KEY,
    order_id       VARCHAR(36)   NOT NULL UNIQUE REFERENCES orders(id),
    method         VARCHAR(20)   NOT NULL
                       CHECK (method IN ('CREDIT_CARD','DEBIT_CARD','UPI','WALLET')),
    status         VARCHAR(10)   NOT NULL DEFAULT 'PENDING'
                       CHECK (status IN ('SUCCESS','FAILED','PENDING')),
    amount_paid    NUMERIC(10,2) NOT NULL,
    currency       CHAR(3)       NOT NULL DEFAULT 'INR',
    transaction_id VARCHAR(100),
    paid_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
