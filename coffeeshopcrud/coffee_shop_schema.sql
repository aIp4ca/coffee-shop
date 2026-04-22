-- ============================================
-- Coffee Shop Inventory System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS coffee_shop_db;
USE coffee_shop_db;

-- Users Table
CREATE TABLE IF NOT EXISTS Users (
    userID INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Staff', 'Barista') NOT NULL DEFAULT 'Staff',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Suppliers Table
CREATE TABLE IF NOT EXISTS Suppliers (
    supplierID INT AUTO_INCREMENT PRIMARY KEY,
    supplierName VARCHAR(100) NOT NULL,
    contactInfo VARCHAR(150),
    status ENUM('Active', 'Inactive') DEFAULT 'Active'
);

-- Items Table
CREATE TABLE IF NOT EXISTS Items (
    itemID INT AUTO_INCREMENT PRIMARY KEY,
    itemName VARCHAR(100) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    supplierID INT,
    FOREIGN KEY (supplierID) REFERENCES Suppliers(supplierID) ON DELETE SET NULL
);

-- Stock Details Table
CREATE TABLE IF NOT EXISTS Stock_Details (
    stockID INT AUTO_INCREMENT PRIMARY KEY,
    itemID INT NOT NULL,
    currentQuantity DECIMAL(10,2) NOT NULL DEFAULT 0,
    minThreshold DECIMAL(10,2) NOT NULL DEFAULT 5,
    lastUpdated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (itemID) REFERENCES Items(itemID) ON DELETE CASCADE
);

-- Transactions Table
CREATE TABLE IF NOT EXISTS Transactions (
    transactionID INT AUTO_INCREMENT PRIMARY KEY,
    stockID INT NOT NULL,
    userID INT NOT NULL,
    quantityChange DECIMAL(10,2) NOT NULL,
    transactionType ENUM('Restock', 'Sale', 'Waste', 'Adjustment') NOT NULL,
    transactionDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (stockID) REFERENCES Stock_Details(stockID),
    FOREIGN KEY (userID) REFERENCES Users(userID)
);

-- ============================================
-- Sample Data
-- ============================================

INSERT INTO Users (username, password, role) VALUES
('admin', 'admin123', 'Admin'),
('juan_barista', 'pass123', 'Barista'),
('maria_staff', 'pass456', 'Staff'),
('pedro_barista', 'pass789', 'Barista'),
('ana_admin', 'admin456', 'Admin');

INSERT INTO Suppliers (supplierName, contactInfo, status) VALUES
('BenCafe Traders', '09171234567', 'Active'),
('Mountain Brew Supply', '09281234568', 'Active'),
('Sweet Goods PH', '09391234569', 'Active'),
('Dairy Fresh Co.', '09401234570', 'Active'),
('Spice Route Inc.', '09511234571', 'Inactive');

INSERT INTO Items (itemName, unit, supplierID) VALUES
('Espresso Beans', 'grams', 1),
('Fresh Milk', 'ml', 4),
('White Sugar', 'grams', 3),
('Peppermint Syrup', 'ml', 5),
('Chocolate Powder', 'grams', 2),
('Vanilla Syrup', 'ml', 3),
('Paper Cups (Small)', 'pcs', 2),
('Paper Cups (Large)', 'pcs', 2);

INSERT INTO Stock_Details (itemID, currentQuantity, minThreshold) VALUES
(1, 5000, 500),
(2, 10000, 1000),
(3, 3000, 300),
(4, 800, 200),
(5, 2000, 200),
(6, 1500, 150),
(7, 300, 50),
(8, 250, 50);

INSERT INTO Transactions (stockID, userID, quantityChange, transactionType) VALUES
(1, 1, 2000, 'Restock'),
(2, 2, -250, 'Sale'),
(3, 2, -30, 'Sale'),
(4, 3, 500, 'Restock'),
(5, 2, -20, 'Sale'),
(1, 2, -30, 'Sale'),
(2, 4, -500, 'Waste'),
(6, 1, 1000, 'Restock');
