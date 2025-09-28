-- MySQL-ready schema for SYOS application
CREATE DATABASE IF NOT EXISTS syos
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
USE syos;

-- Users
CREATE TABLE IF NOT EXISTS users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255),
    role       VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Items
CREATE TABLE IF NOT EXISTS items (
    code         VARCHAR(50) PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    price        DECIMAL(12,2) NOT NULL,
    restock_level INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Batches
CREATE TABLE IF NOT EXISTS batches (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code     VARCHAR(50) NOT NULL,
    purchased_on  DATE NOT NULL,
    qty_initial   INT NOT NULL,
    qty_available INT NOT NULL,
    expires_on    DATE,
    CONSTRAINT fk_batches_item FOREIGN KEY (item_code) REFERENCES items(code) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Batch discounts
CREATE TABLE IF NOT EXISTS batch_discounts (
    batch_id      BIGINT PRIMARY KEY,
    discount_pct  DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_batchdiscount_batch FOREIGN KEY (batch_id) REFERENCES batches(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bills
CREATE TABLE IF NOT EXISTS bills (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT,
    bill_date DATE NOT NULL,
    total     DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_bills_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bill lines
CREATE TABLE IF NOT EXISTS bill_lines (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_id      BIGINT NOT NULL,
    item_code    VARCHAR(50) NOT NULL,
    item_name    VARCHAR(255) NOT NULL,
    unit_price   DECIMAL(12,2) NOT NULL,
    qty          INT NOT NULL,
    discount_pct DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_billline_bill FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE,
    CONSTRAINT fk_billline_item FOREIGN KEY (item_code) REFERENCES items(code) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Receipts
CREATE TABLE IF NOT EXISTS receipts (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT,
    receipt_date DATE NOT NULL,
    total        DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_receipts_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS receipt_lines (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_id BIGINT NOT NULL,
    item_code  VARCHAR(50) NOT NULL,
    name       VARCHAR(255) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    qty        INT NOT NULL,
    discount_pct DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_receiptline_receipt FOREIGN KEY (receipt_id) REFERENCES receipts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Stock levels
CREATE TABLE IF NOT EXISTS stock_levels (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code  VARCHAR(50) NOT NULL,
    location   VARCHAR(50) NOT NULL,
    quantity   INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_stock_item FOREIGN KEY (item_code) REFERENCES items(code) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE UNIQUE INDEX IF NOT EXISTS ux_stock_item_location ON stock_levels(item_code, location);

-- Stock movements
CREATE TABLE IF NOT EXISTS stock_movements (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code      VARCHAR(50) NOT NULL,
    from_location  VARCHAR(50),
    to_location    VARCHAR(50),
    quantity_moved INT NOT NULL,
    movement_type  VARCHAR(50),
    movement_date  DATETIME NOT NULL,
    description    TEXT,
    CONSTRAINT fk_movement_item FOREIGN KEY (item_code) REFERENCES items(code) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seed demo data (user 'poojana' and two items)
INSERT INTO users (username, password, role)
  VALUES ('poojana', '1234', 'CUSTOMER')
  ON DUPLICATE KEY UPDATE username = username;

INSERT INTO items (code, name, price, restock_level)
  VALUES ('ITM001', 'Sugar 1kg', 125.00, 10),
         ('ITM002', 'Rice 5kg', 500.00, 10)
  ON DUPLICATE KEY UPDATE name = VALUES(name), price = VALUES(price), restock_level = VALUES(restock_level);

-- Seed website stock
INSERT INTO stock_levels (item_code, location, quantity)
  VALUES ('ITM001','WEBSITE',50), ('ITM002','WEBSITE',20)
  ON DUPLICATE KEY UPDATE quantity = VALUES(quantity);
