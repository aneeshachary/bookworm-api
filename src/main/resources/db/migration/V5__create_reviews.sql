-- V5: Reviews
CREATE TABLE reviews (
    id         VARCHAR(36)  PRIMARY KEY,
    book_id    VARCHAR(36)  NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    user_id    VARCHAR(36)  NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    rating     SMALLINT     NOT NULL CHECK (rating BETWEEN 1 AND 5),
    body       VARCHAR(100),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (book_id, user_id)
);

CREATE INDEX idx_reviews_book_id ON reviews(book_id);
