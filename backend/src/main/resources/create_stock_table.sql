-- Script pour créer la table stock_products
-- À exécuter dans phpMyAdmin

-- Créer la table stock_products
CREATE TABLE IF NOT EXISTS `stock_products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `purchase_price` decimal(10,2) NOT NULL,
  `selling_price` decimal(10,2) NOT NULL,
  `stock_quantity` int NOT NULL DEFAULT 0,
  `total_sold` int NOT NULL DEFAULT 0,
  `total_revenue` decimal(10,2) NOT NULL DEFAULT 0.00,
  `category` varchar(50) DEFAULT NULL,
  `active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` datetime(6) DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category`),
  KEY `idx_active` (`active`),
  CONSTRAINT `fk_stock_products_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insérer quelques produits de test pour l'utilisateur ID 1
INSERT INTO `stock_products` (`name`, `description`, `purchase_price`, `selling_price`, `stock_quantity`, `total_sold`, `total_revenue`, `category`, `user_id`) VALUES
('Ventilateur Mural ROCH', 'Ventilateur avec télécommande', 35000.00, 45000.00, 15, 5, 225000.00, 'Électroménager', 1),
('MacBook Air', 'Ordinateur portable Apple', 750000.00, 850000.00, 3, 2, 1700000.00, 'Informatique', 1),
('Smartphone Samsung', 'Téléphone portable', 95000.00, 120000.00, 0, 8, 960000.00, 'Téléphonie', 1),
('Écouteurs Bluetooth', 'Écouteurs sans fil', 18000.00, 25000.00, 8, 12, 300000.00, 'Audio', 1),
('Tablette iPad', 'Tablette tactile', 300000.00, 350000.00, 2, 3, 1050000.00, 'Informatique', 1);

-- Insérer quelques produits de test pour l'utilisateur ID 2 (si il existe)
INSERT INTO `stock_products` (`name`, `description`, `purchase_price`, `selling_price`, `stock_quantity`, `total_sold`, `total_revenue`, `category`, `user_id`) VALUES
('Laptop Dell', 'Ordinateur portable Dell', 400000.00, 480000.00, 5, 1, 480000.00, 'Informatique', 2),
('Écran LED 24"', 'Écran LED 24 pouces', 80000.00, 95000.00, 10, 3, 285000.00, 'Informatique', 2);

-- Vérifier que la table a été créée
SELECT 'Table stock_products créée avec succès!' as message;
SELECT COUNT(*) as nombre_produits FROM stock_products;





