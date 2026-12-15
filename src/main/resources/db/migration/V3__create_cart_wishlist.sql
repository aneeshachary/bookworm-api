-- V3: Cart and wishlist
CREATE TABLE carts (
    id      VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart_items (
    id       VARCHAR(36) PRIMARY KEY,
    cart_id  VARCHAR(36) NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    book_id  VARCHAR(36) NOT NULL REFERENCES books(id),
    quantity INTEGER     NOT NULL DEFAULT 1 CHECK (quantity > 0),
    UNIQUE (cart_id, book_id)
);

CREATE INDEX idx_cart_items_cart_id ON cart_items(cart_id);

CREATE TABLE wishlist_items (
    id      VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    book_id VARCHAR(36) NOT NULL REFERENCES books(id),
    UNIQUE (user_id, book_id)
);

CREATE INDEX idx_wishlist_items_user_id ON wishlist_items(user_id);
