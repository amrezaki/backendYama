-- Script pour ajouter la colonne min_quantity à la table products
-- Exécutez ce script dans phpMyAdmin ou votre client MySQL

-- Ajouter la colonne min_quantity avec une valeur par défaut de 1
ALTER TABLE products ADD COLUMN min_quantity INT NOT NULL DEFAULT 1;

-- Mettre à jour les produits existants pour avoir une quantité minimale de 1
UPDATE products SET min_quantity = 1 WHERE min_quantity IS NULL;

-- Ajouter une contrainte pour s'assurer que min_quantity est positif
ALTER TABLE products ADD CONSTRAINT chk_min_quantity_positive CHECK (min_quantity > 0);

-- Vérifier que la colonne a été ajoutée correctement
SELECT id, name, min_quantity FROM products LIMIT 5;
