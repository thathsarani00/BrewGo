-- BrewGo database schema aligned with the current backend DAOs.
-- This file can be run manually or mounted into MySQL's /docker-entrypoint-initdb.d.

CREATE DATABASE IF NOT EXISTS brewgo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE brewgo_db;

CREATE TABLE IF NOT EXISTS users (
    user_id      INT PRIMARY KEY AUTO_INCREMENT,
    firebase_uid VARCHAR(128) UNIQUE NOT NULL,
    name         VARCHAR(100),
    email        VARCHAR(100),
    phone        VARCHAR(20),
    address      TEXT,
    role         ENUM('CUSTOMER','ADMIN','RIDER') DEFAULT 'CUSTOMER',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    category_id   INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description   TEXT
);

CREATE TABLE IF NOT EXISTS products (
    product_id              INT PRIMARY KEY AUTO_INCREMENT,
    categories_category_id  INT NOT NULL,
    name                    VARCHAR(100) NOT NULL,
    description             TEXT,
    price                   DECIMAL(10,2) NOT NULL,
    image_url               VARCHAR(500),
    created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category
        FOREIGN KEY (categories_category_id) REFERENCES categories(category_id)
);

CREATE TABLE IF NOT EXISTS inventory (
    inventory_id        INT PRIMARY KEY AUTO_INCREMENT,
    quantity_available  INT NOT NULL DEFAULT 0,
    last_updated        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    products_product_id INT NOT NULL UNIQUE,
    CONSTRAINT fk_inventory_product
        FOREIGN KEY (products_product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    order_id       INT PRIMARY KEY AUTO_INCREMENT,
    users_user_id  INT NOT NULL,
    total_amount   DECIMAL(10,2) NOT NULL,
    status         ENUM('PENDING','CONFIRMED','PREPARING','READY','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') DEFAULT 'PENDING',
    order_type     ENUM('PICKUP','DELIVERY') DEFAULT 'DELIVERY',
    delivery_address TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user
        FOREIGN KEY (users_user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id        INT PRIMARY KEY AUTO_INCREMENT,
    orders_order_id      INT NOT NULL,
    products_product_id  INT NOT NULL,
    quantity             INT NOT NULL,
    price                DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (orders_order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (products_product_id) REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id         INT PRIMARY KEY AUTO_INCREMENT,
    orders_order_id    INT NOT NULL UNIQUE,
    payment_method     ENUM('CASH','CARD','COD','PAYHERE') DEFAULT 'COD',
    payment_status     ENUM('PENDING','PAID','FAILED','REFUNDED') DEFAULT 'PENDING',
    payhere_payment_id VARCHAR(100) NULL,
    paid_at            TIMESTAMP NULL,
    CONSTRAINT fk_payments_order
        FOREIGN KEY (orders_order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS riders (
    rider_id         INT PRIMARY KEY AUTO_INCREMENT,
    rider_name       VARCHAR(100) NOT NULL,
    current_status   VARCHAR(50) DEFAULT 'AVAILABLE',
    vehicle_number   VARCHAR(50),
    phone            VARCHAR(20),
    users_user_id    INT NULL,
    CONSTRAINT fk_riders_user
        FOREIGN KEY (users_user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS delivery (
    delivery_id        INT PRIMARY KEY AUTO_INCREMENT,
    orders_order_id    INT NOT NULL UNIQUE,
    riders_rider_id    INT NOT NULL,
    rider_name         VARCHAR(100),
    latitude           DECIMAL(10,8) NOT NULL DEFAULT 0,
    longitude          DECIMAL(11,8) NOT NULL DEFAULT 0,
    delivery_status    ENUM('ASSIGNED','PICKED_UP','DELIVERED') DEFAULT 'ASSIGNED',
    CONSTRAINT fk_delivery_order
        FOREIGN KEY (orders_order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_delivery_rider
        FOREIGN KEY (riders_rider_id) REFERENCES riders(rider_id)
);

INSERT INTO categories (category_id, category_name, description) VALUES
    (1, 'Hot Coffee', 'Freshly brewed hot coffee'),
    (2, 'Cold Brew', 'Chilled cold brews'),
    (3, 'Snacks', 'Light bites'),
    (4, 'Specialty', 'Signature drinks')
ON DUPLICATE KEY UPDATE
    category_name = VALUES(category_name),
    description = VALUES(description);

INSERT INTO products (product_id, categories_category_id, name, description, price, image_url) VALUES
    (1, 1, 'Espresso', 'Rich single-shot espresso', 280.00, 'https://picsum.photos/seed/espresso/300/300'),
    (2, 1, 'Cappuccino', 'Espresso with steamed milk foam', 320.00, 'https://picsum.photos/seed/cappuccino/300/300'),
    (3, 1, 'Latte', 'Smooth espresso with steamed milk', 350.00, 'https://picsum.photos/seed/latte/300/300'),
    (4, 1, 'Americano', 'Espresso with hot water', 300.00, 'https://picsum.photos/seed/americano/300/300'),
    (5, 2, 'Cold Brew', '12-hour slow brewed cold coffee', 380.00, 'https://picsum.photos/seed/coldbrew/300/300'),
    (6, 2, 'Iced Latte', 'Latte served over ice', 380.00, 'https://picsum.photos/seed/icedlatte/300/300'),
    (7, 3, 'Croissant', 'Buttery flaky croissant', 250.00, 'https://picsum.photos/seed/croissant/300/300'),
    (8, 3, 'Cheesecake', 'Classic New York cheesecake slice', 450.00, 'https://picsum.photos/seed/cheesecake/300/300'),
    (9, 4, 'Matcha Latte', 'Premium Japanese matcha with milk', 420.00, 'https://picsum.photos/seed/matcha/300/300'),
    (10, 4, 'Mocha', 'Espresso with chocolate and milk', 390.00, 'https://picsum.photos/seed/mocha/300/300')
ON DUPLICATE KEY UPDATE
    categories_category_id = VALUES(categories_category_id),
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    image_url = VALUES(image_url);

INSERT INTO inventory (products_product_id, quantity_available) VALUES
    (1, 99),
    (2, 99),
    (3, 99),
    (4, 99),
    (5, 99),
    (6, 99),
    (7, 99),
    (8, 99),
    (9, 99),
    (10, 99)
ON DUPLICATE KEY UPDATE
    quantity_available = VALUES(quantity_available),
    last_updated = CURRENT_TIMESTAMP;

-- Migrations: add delivery_address to existing orders table if missing
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = 'brewgo_db' AND table_name = 'orders' AND column_name = 'delivery_address');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE orders ADD COLUMN delivery_address TEXT AFTER order_type',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
