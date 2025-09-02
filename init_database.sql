-- Script d'initialisation de la base de données Yama
-- À exécuter dans phpMyAdmin pour que les données apparaissent dans localhost:8080

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS backend_db;
USE backend_db;

-- Table des utilisateurs
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    telephone VARCHAR(20),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des produits
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT DEFAULT 0,
    category VARCHAR(100),
    image_url VARCHAR(500),
    active BOOLEAN DEFAULT TRUE,
    created_by_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by_id) REFERENCES users(id)
);

-- Table des commandes
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    shipping_address TEXT,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Supprimer les données existantes pour éviter les doublons
DELETE FROM orders;
DELETE FROM products;
DELETE FROM users;

-- Insérer des utilisateurs de test
INSERT INTO users (username, email, password, first_name, last_name, telephone, role) VALUES
('admin', 'admin@yama.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin', 'Yama', '+33 1 23 45 67 89', 'ADMIN'),
('john_doe', 'john@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'John', 'Doe', '+33 6 12 34 56 78', 'USER'),
('jane_smith', 'jane@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Jane', 'Smith', '+33 6 98 76 54 32', 'USER'),
('marie_dupont', 'marie@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Marie', 'Dupont', '+33 6 11 22 33 44', 'USER'),
('pierre_martin', 'pierre@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Pierre', 'Martin', '+33 6 55 66 77 88', 'USER');

-- Insérer des produits de test
INSERT INTO products (name, description, price, stock_quantity, category, active, created_by_id) VALUES
('iPhone 15 Pro', 'Smartphone Apple dernière génération avec puce A17 Pro', 1199.00, 25, 'Électronique', TRUE, 1),
('MacBook Air M2', 'Ordinateur portable Apple avec puce M2', 1499.00, 12, 'Informatique', TRUE, 1),
('AirPods Pro', 'Écouteurs sans fil Apple avec réduction de bruit active', 279.00, 50, 'Audio', TRUE, 1),
('iPad Air', 'Tablette Apple polyvalente', 699.00, 30, 'Tablettes', TRUE, 1),
('Apple Watch Series 9', 'Montre connectée Apple avec fonctionnalités avancées', 399.00, 20, 'Montres', TRUE, 1),
('Samsung Galaxy S24', 'Smartphone Android haut de gamme', 999.00, 15, 'Électronique', TRUE, 1),
('Dell XPS 13', 'Ordinateur portable Windows premium', 1299.00, 8, 'Informatique', TRUE, 1),
('Sony WH-1000XM5', 'Casque audio avec réduction de bruit', 349.00, 25, 'Audio', TRUE, 1),
('Microsoft Surface Pro', 'Tablette PC hybride', 899.00, 18, 'Tablettes', TRUE, 1),
('Garmin Fenix 7', 'Montre GPS multisport', 599.00, 12, 'Montres', TRUE, 1);

-- Insérer des commandes de test
INSERT INTO orders (user_id, product_id, quantity, total_amount, status, shipping_address) VALUES
(2, 1, 1, 1199.00, 'PENDING', '123 Rue de la Paix, 75001 Paris'),
(3, 2, 1, 1499.00, 'COMPLETED', '456 Avenue des Champs, 75008 Paris'),
(1, 3, 2, 558.00, 'CANCELLED', '789 Boulevard Saint-Germain, 75006 Paris'),
(2, 4, 1, 699.00, 'PENDING', '123 Rue de la Paix, 75001 Paris'),
(3, 5, 1, 399.00, 'COMPLETED', '456 Avenue des Champs, 75008 Paris'),
(4, 6, 1, 999.00, 'PENDING', '321 Rue du Commerce, 75015 Paris'),
(5, 7, 1, 1299.00, 'COMPLETED', '654 Avenue de la République, 75011 Paris'),
(2, 8, 1, 349.00, 'PENDING', '123 Rue de la Paix, 75001 Paris'),
(3, 9, 1, 899.00, 'COMPLETED', '456 Avenue des Champs, 75008 Paris'),
(4, 10, 1, 599.00, 'PENDING', '321 Rue du Commerce, 75015 Paris');

-- Afficher les statistiques
SELECT 'Utilisateurs' as type, COUNT(*) as count FROM users
UNION ALL
SELECT 'Produits' as type, COUNT(*) as count FROM products WHERE active = TRUE
UNION ALL
SELECT 'Commandes' as type, COUNT(*) as count FROM orders
UNION ALL
SELECT 'Commandes en attente' as type, COUNT(*) as count FROM orders WHERE status = 'PENDING';
