CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(25),
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS addresses (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    title      VARCHAR(40)  NOT NULL,
    city       VARCHAR(80)  NOT NULL,
    street     VARCHAR(160) NOT NULL,
    is_default BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS categories (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug       VARCHAR(40) NOT NULL UNIQUE,
    sort_order INT         NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS products (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug             VARCHAR(80)   NOT NULL UNIQUE,
    name             VARCHAR(120)  NOT NULL,
    brand            VARCHAR(60)   NOT NULL,
    category_id      BIGINT        NOT NULL REFERENCES categories (id),
    description      VARCHAR(2000),
    base_price       DECIMAL(12, 2) NOT NULL CHECK (base_price > 0),
    discount_percent INT           NOT NULL DEFAULT 0 CHECK (discount_percent BETWEEN 0 AND 100),
    image            VARCHAR(160),
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    popularity       INT           NOT NULL DEFAULT 0,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS inventory (
    product_id BIGINT      PRIMARY KEY REFERENCES products (id) ON DELETE CASCADE,
    sku        VARCHAR(40) NOT NULL UNIQUE,
    quantity   INT         NOT NULL CHECK (quantity >= 0),
    min_level  INT         NOT NULL DEFAULT 5 CHECK (min_level >= 0),
    updated_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    quantity   INT    NOT NULL CHECK (quantity > 0),
    UNIQUE (user_id, product_id)
);

CREATE TABLE IF NOT EXISTS discounts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(40)    NOT NULL UNIQUE,
    discount_type  VARCHAR(10)    NOT NULL CHECK (discount_type IN ('PERCENT', 'FIXED')),
    discount_value DECIMAL(12, 2) NOT NULL CHECK (discount_value > 0),
    starts_at      TIMESTAMP,
    ends_at        TIMESTAMP,
    usage_limit    INT,
    used_count     INT            NOT NULL DEFAULT 0,
    active         BOOLEAN        NOT NULL DEFAULT TRUE,
    product_id     BIGINT REFERENCES products (id) ON DELETE CASCADE,
    category_id    BIGINT REFERENCES categories (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number   VARCHAR(20)    NOT NULL UNIQUE,
    user_id        BIGINT         NOT NULL REFERENCES users (id),
    status         VARCHAR(12)    NOT NULL CHECK (status IN ('PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    subtotal       DECIMAL(12, 2) NOT NULL,
    discount_total DECIMAL(12, 2) NOT NULL DEFAULT 0,
    shipping       DECIMAL(12, 2) NOT NULL DEFAULT 0,
    total          DECIMAL(12, 2) NOT NULL,
    full_name      VARCHAR(100)   NOT NULL,
    phone          VARCHAR(25)    NOT NULL,
    address        VARCHAR(255)   NOT NULL,
    payment_method VARCHAR(20)    NOT NULL,
    card_last4     VARCHAR(4),
    promo_code     VARCHAR(40),
    stock_restored BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id   BIGINT         NOT NULL REFERENCES products (id),
    product_name VARCHAR(120)   NOT NULL,
    unit_price   DECIMAL(12, 2) NOT NULL,
    quantity     INT            NOT NULL CHECK (quantity > 0),
    line_total   DECIMAL(12, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS reviews (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id  BIGINT        NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    user_id     BIGINT        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    rating      INT           NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review_text VARCHAR(1000),
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS wishlist_items (
    user_id    BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, product_id)
);

CREATE TABLE IF NOT EXISTS subscribers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    email      VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------- stage 3-4 additions (safe to run on an existing database) ----------

-- Display name for categories created in the admin panel (seeded categories use messages_*.properties)
ALTER TABLE categories ADD COLUMN IF NOT EXISTS name VARCHAR(60);

-- One review per customer and product (Review = association class of the N:M User <-> Product)
ALTER TABLE reviews ADD CONSTRAINT IF NOT EXISTS uq_review_user_product UNIQUE (product_id, user_id);

-- Who changed the status of an order and when (1:N Order -> history)
CREATE TABLE IF NOT EXISTS order_status_history (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT      NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    status     VARCHAR(12) NOT NULL,
    changed_by VARCHAR(30) NOT NULL,
    changed_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Marks which parts of data.sql were already loaded, so a restart never re-inserts deleted rows
CREATE TABLE IF NOT EXISTS app_seed (
    name      VARCHAR(40) PRIMARY KEY,
    loaded_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
