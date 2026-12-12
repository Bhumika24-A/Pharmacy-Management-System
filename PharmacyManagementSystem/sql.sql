CREATE DATABASE pharmacy_db; USE pharmacy_db;

CREATE TABLE category (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE supplier (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(15),
    email VARCHAR(100),
    address TEXT
);

CREATE TABLE medicine (
    medicine_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    generic_name VARCHAR(150),
    category_id INT,
    dosage_form VARCHAR(50),
    strength VARCHAR(50),
    unit_price DECIMAL(10,2),
    reorder_level INT DEFAULT 10,
    current_stock INT DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES category(category_id)
);

CREATE TABLE batch (
    batch_id INT PRIMARY KEY AUTO_INCREMENT,
    medicine_id INT NOT NULL,
    supplier_id INT NOT NULL,
    batch_number VARCHAR(50),
    manufacture_date DATE,
    expiry_date DATE NOT NULL,
    quantity INT NOT NULL,
    purchase_price DECIMAL(10,2),
    FOREIGN KEY (medicine_id) REFERENCES medicine(medicine_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
);

CREATE TABLE customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(15)
);

CREATE TABLE sale (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    sale_date DATETIME DEFAULT NOW(),
    total_amount DECIMAL(10,2),
    payment_method ENUM('cash','card','upi') DEFAULT 'cash',
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
);

CREATE TABLE sale_item (
    sale_item_id INT PRIMARY KEY AUTO_INCREMENT,
    sale_id INT NOT NULL,
    batch_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2),
    FOREIGN KEY (sale_id) REFERENCES sale(sale_id),
    FOREIGN KEY (batch_id) REFERENCES batch(batch_id)
);