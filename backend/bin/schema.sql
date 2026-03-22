-- BrewGo Database Schema
-- Run this in MySQL before starting the backend

CREATE DATABASE IF NOT EXISTS brewgo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE brewgo_db;

CREATE TABLE IF NOT EXISTS users (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    firebase_uid VARCHAR(128) UNIQUE NOT NULL,
    name         VARCHAR(100),
    email        VARCHAR(100),
    phone        VARCHAR(20),
    address      TEXT,
    role         ENUM('CUSTOMER','ADMIN','RIDER') DEFAULT 'CUSTOMER',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    is_active   BOOLEAN DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    category_id  INT,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    price        DECIMAL(10,2) NOT NULL,
    image_url    VARCHAR(500),
    is_available BOOLEAN DEFAULT TRUE,
    stock_qty    INT DEFAULT 0,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    user_id          VARCHAR(128) NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL,
    payment_method   VARCHAR(50),
    payment_status   VARCHAR(50) DEFAULT 'PENDING',
    order_status     VARCHAR(50) DEFAULT 'PENDING',
    delivery_type    VARCHAR(20),
    delivery_address TEXT,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    order_id     INT NOT NULL,
    product_id   INT NOT NULL,
    product_name VARCHAR(100),
    quantity     INT NOT NULL,
    unit_price   DECIMAL(10,2) NOT NULL,
    subtotal     DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS tracking_locations (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    order_id   INT UNIQUE NOT NULL,
    latitude   DECIMAL(10,8) NOT NULL,
    longitude  DECIMAL(11,8) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- Sample data
INSERT INTO categories (name, description, is_active) VALUES
    ('Hot Coffee',  'Freshly brewed hot coffee',  TRUE),
    ('Cold Brew',   'Chilled cold brews',          TRUE),
    ('Snacks',      'Light bites',                 TRUE),
    ('Specialty',   'Signature drinks',            TRUE);

INSERT INTO products (category_id, name, description, price, image_url, is_available, stock_qty) VALUES
    (1, 'Espresso',     'Rich single-shot espresso',          280.00, 'https://picsum.photos/seed/espresso/300/300',    TRUE, 99),
    (1, 'Cappuccino',   'Espresso with steamed milk foam',    320.00, 'https://picsum.photos/seed/cappuccino/300/300',  TRUE, 99),
    (1, 'Latte',        'Smooth espresso with steamed milk',  350.00, 'https://picsum.photos/seed/latte/300/300',       TRUE, 99),
    (1, 'Americano',    'Espresso with hot water',            300.00, 'https://picsum.photos/seed/americano/300/300',   TRUE, 99),
    (2, 'Cold Brew',    '12-hour slow brewed cold coffee',    380.00, 'https://picsum.photos/seed/coldbrew/300/300',    TRUE, 99),
    (2, 'Iced Latte',   'Latte served over ice',              380.00, 'https://picsum.photos/seed/icedlatte/300/300',   TRUE, 99),
    (3, 'Croissant',    'Buttery flaky croissant',            250.00, 'https://picsum.photos/seed/croissant/300/300',   TRUE, 99),
    (3, 'Cheesecake',   'Classic New York cheesecake slice',  450.00, 'https://picsum.photos/seed/cheesecake/300/300',  TRUE, 99),
    (4, 'Matcha Latte', 'Premium Japanese matcha with milk',  420.00, 'https://picsum.photos/seed/matcha/300/300',      TRUE, 99),
    (4, 'Mocha',        'Espresso with chocolate and milk',   390.00, 'https://picsum.photos/seed/mocha/300/300',       TRUE, 99);
