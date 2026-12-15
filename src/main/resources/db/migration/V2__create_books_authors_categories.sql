-- V2: Authors, categories, books
CREATE TABLE authors (
    id         VARCHAR(36)  PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    avatar_url TEXT,
    bio        TEXT
);

CREATE TABLE categories (
    id    VARCHAR(36)  PRIMARY KEY,
    slug  VARCHAR(100) NOT NULL UNIQUE,
    label VARCHAR(100) NOT NULL
);

CREATE TABLE books (
    id              VARCHAR(36)    PRIMARY KEY,
    title           VARCHAR(500)   NOT NULL,
    author_id       VARCHAR(36)    NOT NULL REFERENCES authors(id),
    category_id     VARCHAR(36)    REFERENCES categories(id),
    publisher_id    VARCHAR(36),
    publisher_name  VARCHAR(255),
    description     TEXT,
    cover_image_url TEXT           NOT NULL,
    format          VARCHAR(20)    NOT NULL CHECK (format IN ('PAPERBACK','HARDCOVER','EBOOK')),
    genres          JSONB,
    price           NUMERIC(10,2)  NOT NULL,
    currency        CHAR(3)        NOT NULL DEFAULT 'INR',
    language        VARCHAR(50),
    rating          DOUBLE PRECISION,
    copies_sold     INTEGER        DEFAULT 0,
    delivery_date   DATE
);

CREATE INDEX idx_books_author_id   ON books(author_id);
CREATE INDEX idx_books_category_id ON books(category_id);
CREATE INDEX idx_books_price       ON books(price);
-- Full-text search index
CREATE INDEX idx_books_title_fts ON books USING gin(to_tsvector('english', title));

-- Seed categories
INSERT INTO categories (id, slug, label) VALUES
  (gen_random_uuid()::text, 'romance',         'Romance'),
  (gen_random_uuid()::text, 'mystery',         'Mystery'),
  (gen_random_uuid()::text, 'science-fiction', 'Science Fiction'),
  (gen_random_uuid()::text, 'fantasy',         'Fantasy'),
  (gen_random_uuid()::text, 'historical',      'Historical'),
  (gen_random_uuid()::text, 'biography',       'Biography'),
  (gen_random_uuid()::text, 'self-help',       'Self-Help'),
  (gen_random_uuid()::text, 'memoir',          'Memoir'),
  (gen_random_uuid()::text, 'travel',          'Travel'),
  (gen_random_uuid()::text, 'cooking',         'Cooking'),
  (gen_random_uuid()::text, 'childrens',       'Children''s'),
  (gen_random_uuid()::text, 'young-adult',     'Young Adult'),
  (gen_random_uuid()::text, 'comics',          'Comics & Graphic Novels'),
  (gen_random_uuid()::text, 'poetry',          'Poetry'),
  (gen_random_uuid()::text, 'drama',           'Drama'),
  (gen_random_uuid()::text, 'science',         'Science'),
  (gen_random_uuid()::text, 'philosophy',      'Philosophy'),
  (gen_random_uuid()::text, 'religion',        'Religion'),
  (gen_random_uuid()::text, 'language',        'Language Learning'),
  (gen_random_uuid()::text, 'non-fiction',     'Non-Fiction');
