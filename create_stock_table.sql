-- Script pour créer la table stock_products
-- À exécuter dans phpMyAdmin ou MySQL Workbench

USE yama;

-- Créer la table stock_products
CREATE TABLE IF NOT EXISTS stock_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    purchase_price DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL,
    category VARCHAR(50),
    total_sold INT NOT NULL DEFAULT 0,
    total_revenue DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    user_id BIGINT NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Créer les index pour améliorer les performances
CREATE INDEX idx_stock_products_user_id ON stock_products(user_id);
CREATE INDEX idx_stock_products_active ON stock_products(active);
CREATE INDEX idx_stock_products_category ON stock_products(category);
CREATE INDEX idx_stock_products_created_at ON stock_products(created_at);

-- Insérer des données de test pour l'utilisateur avec ID 1
INSERT INTO stock_products (name, description, purchase_price, selling_price, stock_quantity, category, user_id) VALUES
('Ventilateur Mural ROCH', 'Ventilateur avec télécommande', 35000.00, 45000.00, 15, 'Électroménager', 1),
('MacBook Air', 'Ordinateur portable Apple', 750000.00, 850000.00, 3, 'Informatique', 1),
('Smartphone Samsung', 'Téléphone portable', 95000.00, 120000.00, 0, 'Téléphonie', 1),
('Écouteurs Bluetooth', 'Écouteurs sans fil', 18000.00, 25000.00, 8, 'Audio', 1),
('Tablette iPad', 'Tablette tactile', 300000.00, 350000.00, 2, 'Informatique', 1);

-- Insérer des données de test pour l'utilisateur avec ID 2
INSERT INTO stock_products (name, description, purchase_price, selling_price, stock_quantity, category, user_id) VALUES
('Télévision LED 55"', 'Télévision haute définition', 250000.00, 320000.00, 5, 'Électronique', 2),
('Machine à laver', 'Machine à laver automatique', 180000.00, 220000.00, 3, 'Électroménager', 2),
('Réfrigérateur', 'Réfrigérateur 2 portes', 280000.00, 350000.00, 2, 'Électroménager', 2);

-- Vérifier que la table a été créée
SELECT 'Table stock_products créée avec succès!' as message;

-- Afficher la structure de la table
DESCRIBE stock_products;

-- Afficher les données insérées
SELECT * FROM stock_products;






