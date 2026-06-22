-- MySQL Database Script for B2B eCommerce Item Master Module
-- Create Database
CREATE DATABASE IF NOT EXISTS item_master_db;
USE item_master_db;

-- --------------------------------------------------------
-- Table Structure for unit_master
-- --------------------------------------------------------
DROP TABLE IF EXISTS item_master;
DROP TABLE IF EXISTS gst_master;
DROP TABLE IF EXISTS unit_master;

CREATE TABLE unit_master (
    unit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    unit_name VARCHAR(50) NOT NULL
);

-- Seed Data for unit_master
INSERT INTO unit_master (unit_name) VALUES ('Nos');
INSERT INTO unit_master (unit_name) VALUES ('Kg');
INSERT INTO unit_master (unit_name) VALUES ('Gram');
INSERT INTO unit_master (unit_name) VALUES ('Litre');
INSERT INTO unit_master (unit_name) VALUES ('Meter');
INSERT INTO unit_master (unit_name) VALUES ('Box');
INSERT INTO unit_master (unit_name) VALUES ('Packet');

-- --------------------------------------------------------
-- Table Structure for gst_master
-- --------------------------------------------------------
CREATE TABLE gst_master (
    gst_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hsn_code VARCHAR(20) UNIQUE,
    gst_rate DECIMAL(5,2)
);

-- Seed Data for gst_master
INSERT INTO gst_master (hsn_code, gst_rate) VALUES ('1001', 0.00);
INSERT INTO gst_master (hsn_code, gst_rate) VALUES ('2106', 5.00);
INSERT INTO gst_master (hsn_code, gst_rate) VALUES ('3304', 18.00);
INSERT INTO gst_master (hsn_code, gst_rate) VALUES ('8471', 18.00);

-- --------------------------------------------------------
-- Table Structure for item_master
-- --------------------------------------------------------
CREATE TABLE item_master (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(50) UNIQUE NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    description TEXT,
    unit_id BIGINT,
    hsn_code VARCHAR(20),
    gst_rate DECIMAL(5,2),
    purchase_price DECIMAL(10,2),
    selling_price DECIMAL(10,2),
    stock_qty INT,
    status VARCHAR(20),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (unit_id) REFERENCES unit_master(unit_id)
);

-- Seed Data for item_master
INSERT INTO item_master (item_code, item_name, description, unit_id, hsn_code, gst_rate, purchase_price, selling_price, stock_qty, status)
VALUES ('ITM001', 'Dell Laptop', 'Core i5 Laptop, 16GB RAM, 512GB SSD', 1, '8471', 18.00, 35000.00, 42000.00, 50, 'ACTIVE');

INSERT INTO item_master (item_code, item_name, description, unit_id, hsn_code, gst_rate, purchase_price, selling_price, stock_qty, status)
VALUES ('ITM002', 'Basmati Rice 1kg', 'Premium Basmati Rice packet', 7, '1001', 0.00, 90.00, 110.00, 200, 'ACTIVE');

INSERT INTO item_master (item_code, item_name, description, unit_id, hsn_code, gst_rate, purchase_price, selling_price, stock_qty, status)
VALUES ('ITM003', 'Face Cream', 'Moisturizing Face Cream 50g', 3, '3304', 18.00, 250.00, 320.00, 100, 'ACTIVE');
