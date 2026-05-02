-- ═══════════════════════════════════════════════════════════════════════════
--  inventory_ms_schema.sql
--  Inventory Management System – Complete MySQL Database Schema
--
--  HOW TO RUN:
--    mysql -u root -p < inventory_ms_schema.sql
--  OR paste into MySQL Workbench / DBeaver and execute.
-- ═══════════════════════════════════════════════════════════════════════════

-- ── 1. Create & select the database ─────────────────────────────────────────
CREATE DATABASE IF NOT EXISTS inventory_ms
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventory_ms;

-- ── 2. users table ───────────────────────────────────────────────────────────
--  Stores login credentials for the application.
--  In production, replace `password_hash` with a bcrypt/SHA-256 digest.
-- ────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id            INT           NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)   NOT NULL,
    password_hash VARCHAR(255)  NOT NULL,        -- store hashed passwords in prod
    role          ENUM('ADMIN','STAFF')
                  NOT NULL DEFAULT 'STAFF',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login    DATETIME      NULL,

    CONSTRAINT pk_users        PRIMARY KEY (id),
    CONSTRAINT uq_users_uname  UNIQUE (username)
) ENGINE=InnoDB;

-- ── 3. categories table ──────────────────────────────────────────────────────
--  Lookup table so category names are consistent and reusable.
-- ────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
    id   INT          NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,

    CONSTRAINT pk_categories       PRIMARY KEY (id),
    CONSTRAINT uq_categories_name  UNIQUE (name)
) ENGINE=InnoDB;

-- ── 4. products table ────────────────────────────────────────────────────────
--  Core inventory table – one row per distinct product.
-- ────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS products (
    id             VARCHAR(20)    NOT NULL,       -- user-assigned ID, e.g. "PRD-001"
    name           VARCHAR(100)   NOT NULL,
    category_id    INT            NOT NULL,
    quantity       INT            NOT NULL DEFAULT 0,
    price          DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    low_stock_qty  INT            NOT NULL DEFAULT 10,  -- alert threshold
    created_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP
                                           ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_products         PRIMARY KEY (id),
    CONSTRAINT fk_products_cat     FOREIGN KEY (category_id)
                                   REFERENCES categories(id)
                                   ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_qty_positive    CHECK (quantity   >= 0),
    CONSTRAINT chk_price_positive  CHECK (price      >= 0),
    CONSTRAINT chk_low_stock_pos   CHECK (low_stock_qty > 0)
) ENGINE=InnoDB;

-- ── 5. audit_log table ───────────────────────────────────────────────────────
--  Records every INSERT / UPDATE / DELETE action for traceability.
-- ────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    action       ENUM('INSERT','UPDATE','DELETE') NOT NULL,
    table_name   VARCHAR(50)  NOT NULL,
    record_id    VARCHAR(50)  NOT NULL,   -- the affected product/user ID
    changed_by   VARCHAR(50)  NULL,       -- username (application-level)
    change_desc  TEXT         NULL,       -- human-readable summary
    changed_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_audit PRIMARY KEY (id)
) ENGINE=InnoDB;

-- ── 6. Indexes for query performance ─────────────────────────────────────────
CREATE INDEX idx_products_name      ON products (name);
CREATE INDEX idx_products_category  ON products (category_id);
CREATE INDEX idx_products_quantity  ON products (quantity);
CREATE INDEX idx_audit_table        ON audit_log (table_name, record_id);

-- ── 7. Seed data: categories ─────────────────────────────────────────────────
INSERT INTO categories (name) VALUES
    ('Electronics'),
    ('Clothing'),
    ('Food & Beverages'),
    ('Furniture'),
    ('Books'),
    ('Stationery'),
    ('Health & Beauty'),
    ('Sports'),
    ('Toys'),
    ('Other');

-- ── 8. Seed data: default admin user ─────────────────────────────────────────
--  Password stored as plain text here for demo purposes.
--  Replace with a SHA-256 / bcrypt hash in any real deployment.
INSERT INTO users (username, password_hash, role) VALUES
    ('admin', 'admin123', 'ADMIN');

-- ── 9. Seed data: sample products ────────────────────────────────────────────
INSERT INTO products (id, name, category_id, quantity, price) VALUES
    ('PRD-001', 'Wireless Mouse',          1, 45,  699.00),
    ('PRD-002', 'Mechanical Keyboard',     1,  8, 3499.00),   -- low stock
    ('PRD-003', 'USB-C Hub (7-in-1)',      1, 22, 1299.00),
    ('PRD-004', 'Office Chair',            4,  3, 8999.00),   -- low stock
    ('PRD-005', 'A4 Notebook (Pack of 5)', 6, 120,  199.00),
    ('PRD-006', 'Hand Sanitizer 500ml',    7, 200,   89.00),
    ('PRD-007', 'Python Programming Book', 5,  6, 549.00),    -- low stock
    ('PRD-008', 'Yoga Mat',                8, 30, 799.00),
    ('PRD-009', 'Polo T-Shirt (XL)',       2, 55, 449.00),
    ('PRD-010', 'Green Tea (50 bags)',     3, 18, 249.00);

-- ── 10. Useful VIEWs ─────────────────────────────────────────────────────────

-- Full product view (joins category name in)
CREATE OR REPLACE VIEW v_products AS
    SELECT
        p.id,
        p.name,
        c.name          AS category,
        p.quantity,
        p.price,
        (p.quantity * p.price) AS total_value,
        p.low_stock_qty,
        CASE WHEN p.quantity < p.low_stock_qty THEN 'YES' ELSE 'NO' END AS is_low_stock,
        p.created_at,
        p.updated_at
    FROM products p
    JOIN categories c ON c.id = p.category_id;

-- Low-stock alert view
CREATE OR REPLACE VIEW v_low_stock AS
    SELECT * FROM v_products
    WHERE is_low_stock = 'YES'
    ORDER BY quantity ASC;

-- Inventory summary view (for the dashboard)
CREATE OR REPLACE VIEW v_inventory_summary AS
    SELECT
        COUNT(*)                    AS total_products,
        SUM(quantity)               AS total_units,
        SUM(quantity * price)       AS total_inventory_value,
        SUM(CASE WHEN quantity < low_stock_qty THEN 1 ELSE 0 END) AS low_stock_count
    FROM products;

-- ── 11. Stored Procedure: search products ────────────────────────────────────
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_search_products(IN search_term VARCHAR(100))
BEGIN
    SELECT * FROM v_products
    WHERE id   LIKE CONCAT('%', search_term, '%')
       OR name LIKE CONCAT('%', search_term, '%')
    ORDER BY name;
END$$

-- Stored Procedure: get dashboard summary
CREATE PROCEDURE IF NOT EXISTS sp_dashboard_summary()
BEGIN
    SELECT * FROM v_inventory_summary;
END$$

DELIMITER ;

-- ── Done ─────────────────────────────────────────────────────────────────────
SELECT 'Schema created successfully.' AS Status;
SELECT * FROM v_inventory_summary;
