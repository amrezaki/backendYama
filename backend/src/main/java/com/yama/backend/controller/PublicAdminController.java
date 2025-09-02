package com.yama.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/public")
public class PublicAdminController {
    
    @Autowired
    private DataSource dataSource;
    
    // Dossier pour stocker les images uploadées
    private static final String UPLOAD_DIR = "uploads/";
    
    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("image") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Créer le dossier uploads s'il n'existe pas
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // Générer un nom de fichier unique
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + fileExtension;
            
            // Sauvegarder le fichier
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            Files.write(filePath, file.getBytes());
            
            // Retourner l'URL de l'image
            String imageUrl = "/uploads/" + filename;
            
            response.put("status", "success");
            response.put("message", "Image uploadée avec succès");
            response.put("imageUrl", imageUrl);
            response.put("filename", filename);
            
        } catch (IOException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de l'upload de l'image: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> users = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, username, email, first_name, last_name, telephone, role, created_at FROM users ORDER BY created_at DESC")) {
            
            while (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("id", rs.getLong("id"));
                user.put("username", rs.getString("username"));
                user.put("email", rs.getString("email"));
                user.put("firstName", rs.getString("first_name"));
                user.put("lastName", rs.getString("last_name"));
                user.put("telephone", rs.getString("telephone"));
                user.put("role", rs.getString("role"));
                user.put("createdAt", rs.getTimestamp("created_at"));
                users.add(user);
            }
            
            response.put("status", "success");
            response.put("users", users);
            response.put("count", users.size());
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des utilisateurs: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getAllProducts() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> products = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products ORDER BY created_at DESC")) {
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("id", rs.getLong("id"));
                product.put("name", rs.getString("name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getBigDecimal("price"));
                product.put("stockQuantity", rs.getInt("stock_quantity"));
                product.put("minQuantity", rs.getInt("min_quantity"));
                product.put("category", rs.getString("category"));
                product.put("imageUrl", rs.getString("image_url"));
                product.put("active", rs.getBoolean("active"));
                product.put("createdAt", rs.getTimestamp("created_at"));
                products.add(product);
            }
            
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des produits: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/products/user/{userId}")
    public ResponseEntity<Map<String, Object>> getProductsByUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> products = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT p.*, u.username as creator_name FROM products p " +
                 "LEFT JOIN users u ON p.created_by = u.id " +
                 "WHERE p.created_by = ? AND p.active = true " +
                 "ORDER BY p.created_at DESC")) {
            
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("id", rs.getLong("id"));
                product.put("name", rs.getString("name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getBigDecimal("price"));
                product.put("stockQuantity", rs.getInt("stock_quantity"));
                product.put("minQuantity", rs.getInt("min_quantity"));
                product.put("category", rs.getString("category"));
                product.put("imageUrl", rs.getString("image_url"));
                product.put("active", rs.getBoolean("active"));
                product.put("createdAt", rs.getTimestamp("created_at"));
                product.put("createdBy", rs.getLong("created_by"));
                product.put("creatorName", rs.getString("creator_name"));
                products.add(product);
            }
            
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            response.put("userId", userId);
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des produits de l'utilisateur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/products/my-products")
    public ResponseEntity<Map<String, Object>> getMyProducts(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> products = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT p.*, u.username as creator_name FROM products p " +
                 "LEFT JOIN users u ON p.created_by = u.id " +
                 "WHERE u.username = ? AND p.active = true " +
                 "ORDER BY p.created_at DESC")) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("id", rs.getLong("id"));
                product.put("name", rs.getString("name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getBigDecimal("price"));
                product.put("stockQuantity", rs.getInt("stock_quantity"));
                product.put("minQuantity", rs.getInt("min_quantity"));
                product.put("category", rs.getString("category"));
                product.put("imageUrl", rs.getString("image_url"));
                product.put("active", rs.getBoolean("active"));
                product.put("createdAt", rs.getTimestamp("created_at"));
                product.put("createdBy", rs.getLong("created_by"));
                product.put("creatorName", rs.getString("creator_name"));
                products.add(product);
            }
            
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            response.put("username", username);
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération de vos produits: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> createProduct(@RequestBody Map<String, Object> productData) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            String sql = "INSERT INTO products (name, description, price, stock_quantity, category, image_url, active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, (String) productData.get("name"));
                pstmt.setString(2, (String) productData.get("description"));
                pstmt.setBigDecimal(3, new java.math.BigDecimal(productData.get("price").toString()));
                pstmt.setInt(4, Integer.parseInt(productData.get("stockQuantity").toString()));
                pstmt.setString(5, (String) productData.get("category"));
                pstmt.setString(6, (String) productData.get("imageUrl"));
                pstmt.setBoolean(7, productData.get("active") != null ? Boolean.parseBoolean(productData.get("active").toString()) : true);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            response.put("status", "success");
                            response.put("message", "Produit créé avec succès");
                            response.put("productId", generatedKeys.getLong(1));
                        }
                    }
                } else {
                    response.put("status", "error");
                    response.put("message", "Impossible de créer le produit");
                }
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la création du produit: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> productData) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            String sql = "UPDATE products SET name=?, description=?, price=?, stock_quantity=?, category=?, image_url=?, active=? WHERE id=?";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, (String) productData.get("name"));
                pstmt.setString(2, (String) productData.get("description"));
                pstmt.setBigDecimal(3, new java.math.BigDecimal(productData.get("price").toString()));
                pstmt.setInt(4, Integer.parseInt(productData.get("stockQuantity").toString()));
                pstmt.setString(5, (String) productData.get("category"));
                pstmt.setString(6, (String) productData.get("imageUrl"));
                pstmt.setBoolean(7, productData.get("active") != null ? Boolean.parseBoolean(productData.get("active").toString()) : true);
                pstmt.setLong(8, id);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    response.put("status", "success");
                    response.put("message", "Produit mis à jour avec succès");
                } else {
                    response.put("status", "error");
                    response.put("message", "Produit non trouvé");
                }
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour du produit: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            
            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("status", "success");
                response.put("message", "Produit supprimé avec succès");
            } else {
                response.put("status", "error");
                response.put("message", "Produit non trouvé");
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la suppression du produit: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/orders")
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> orders = new ArrayList<>();
        
                    try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT o.id, o.user_id, o.product_id, o.quantity, o.total_amount, o.status, o.order_date, o.shipping_address, o.notes, u.username, p.name as product_name, p.price as product_price FROM orders o LEFT JOIN users u ON o.user_id = u.id LEFT JOIN products p ON o.product_id = p.id ORDER BY o.order_date DESC")) {
            
            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                order.put("id", rs.getLong("id"));
                order.put("userId", rs.getLong("user_id"));
                order.put("username", rs.getString("username"));
                order.put("productId", rs.getLong("product_id"));
                order.put("productName", rs.getString("product_name"));
                order.put("productPrice", rs.getBigDecimal("product_price"));
                order.put("quantity", rs.getInt("quantity"));
                order.put("totalAmount", rs.getBigDecimal("total_amount"));
                order.put("status", rs.getString("status"));
                order.put("orderDate", rs.getTimestamp("order_date"));
                order.put("shippingAddress", rs.getString("shipping_address"));
                order.put("notes", rs.getString("notes"));
                orders.add(order);
            }
            
            response.put("status", "success");
            response.put("orders", orders);
            response.put("count", orders.size());
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des commandes: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> orderData) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            // Récupérer les informations du produit pour valider la quantité minimale
            Long productId = Long.parseLong(orderData.get("productId").toString());
            Integer requestedQuantity = Integer.parseInt(orderData.get("quantity").toString());
            
            // Vérifier la quantité minimale du produit
            try (PreparedStatement productStmt = conn.prepareStatement("SELECT min_quantity, stock_quantity FROM products WHERE id = ?")) {
                productStmt.setLong(1, productId);
                try (ResultSet productRs = productStmt.executeQuery()) {
                    if (productRs.next()) {
                        int minQuantity = productRs.getInt("min_quantity");
                        int stockQuantity = productRs.getInt("stock_quantity");
                        
                        // Valider la quantité minimale
                        if (requestedQuantity < minQuantity) {
                            response.put("status", "error");
                            response.put("message", "La quantité minimale requise pour commander ce produit est de " + minQuantity + " unité(s)");
                            return ResponseEntity.ok(response);
                        }
                        
                        // Valider le stock disponible
                        if (requestedQuantity > stockQuantity) {
                            response.put("status", "error");
                            response.put("message", "Stock insuffisant. Stock disponible: " + stockQuantity + " unité(s)");
                            return ResponseEntity.ok(response);
                        }
                    } else {
                        response.put("status", "error");
                        response.put("message", "Produit non trouvé");
                        return ResponseEntity.ok(response);
                    }
                }
            }
            
            // Créer la commande si la validation passe
            try (PreparedStatement pstmt = conn.prepareStatement("INSERT INTO orders (user_id, product_id, quantity, total_amount, status, shipping_address, notes, order_date) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())", Statement.RETURN_GENERATED_KEYS)) {
                
                pstmt.setLong(1, Long.parseLong(orderData.get("userId").toString()));
                pstmt.setLong(2, productId);
                pstmt.setInt(3, requestedQuantity);
                pstmt.setBigDecimal(4, new java.math.BigDecimal(orderData.get("totalAmount").toString()));
                pstmt.setString(5, "PENDING");
                pstmt.setString(6, orderData.get("shippingAddress").toString());
                pstmt.setString(7, orderData.getOrDefault("notes", "").toString());
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Get the generated order ID
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            long orderId = rs.getLong(1);
                            
                            // Update product stock
                            try (PreparedStatement stockStmt = conn.prepareStatement("UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ?")) {
                                stockStmt.setInt(1, requestedQuantity);
                                stockStmt.setLong(2, productId);
                                stockStmt.executeUpdate();
                            }
                            
                            response.put("status", "success");
                            response.put("message", "Commande créée avec succès");
                            response.put("orderId", orderId);
                        }
                    }
                } else {
                    response.put("status", "error");
                    response.put("message", "Erreur lors de la création de la commande");
                }
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la création de la commande: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(@PathVariable Long orderId, @RequestBody Map<String, String> statusData) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            
            pstmt.setString(1, statusData.get("status"));
            pstmt.setLong(2, orderId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("status", "success");
                response.put("message", "Statut de la commande mis à jour avec succès");
            } else {
                response.put("status", "error");
                response.put("message", "Commande non trouvée");
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour du statut: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<Map<String, Object>> deleteOrder(@PathVariable Long orderId) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            // First, get the order details to restore stock
            Long productId = null;
            Integer quantity = null;
            String status = null;
            
            try (PreparedStatement getStmt = conn.prepareStatement("SELECT product_id, quantity, status FROM orders WHERE id = ?")) {
                getStmt.setLong(1, orderId);
                try (ResultSet rs = getStmt.executeQuery()) {
                    if (rs.next()) {
                        productId = rs.getLong("product_id");
                        quantity = rs.getInt("quantity");
                        status = rs.getString("status");
                    }
                }
            }
            
            // Delete the order
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                pstmt.setLong(1, orderId);
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Restore stock if order was pending or cancelled
                    if (productId != null && quantity != null && 
                        ("PENDING".equals(status) || "CANCELLED".equals(status))) {
                        try (PreparedStatement stockStmt = conn.prepareStatement("UPDATE products SET stock_quantity = stock_quantity + ? WHERE id = ?")) {
                            stockStmt.setInt(1, quantity);
                            stockStmt.setLong(2, productId);
                            stockStmt.executeUpdate();
                        }
                    }
                    
                    response.put("status", "success");
                    response.put("message", "Commande supprimée avec succès");
                } else {
                    response.put("status", "error");
                    response.put("message", "Commande non trouvée");
                }
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la suppression de la commande: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            // Compter les utilisateurs
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users")) {
                if (rs.next()) {
                    stats.put("users", rs.getLong("count"));
                }
            }
            
            // Compter les produits
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM products")) {
                if (rs.next()) {
                    stats.put("products", rs.getLong("count"));
                }
            }
            
            // Compter les commandes
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM orders")) {
                if (rs.next()) {
                    stats.put("orders", rs.getLong("count"));
                }
            }
            
            // Compter les commandes en attente
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM orders WHERE status = 'PENDING'")) {
                if (rs.next()) {
                    stats.put("pendingOrders", rs.getLong("count"));
                }
            }
            
            response.put("status", "success");
            response.put("stats", stats);
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des statistiques: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/database-structure")
    public ResponseEntity<Map<String, Object>> getDatabaseStructure() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> tables = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
            
            while (rs.next()) {
                Map<String, Object> table = new HashMap<>();
                String tableName = rs.getString(1);
                table.put("name", tableName);
                
                // Récupérer la structure de chaque table
                List<Map<String, Object>> columns = new ArrayList<>();
                try (Statement colStmt = conn.createStatement();
                     ResultSet colRs = colStmt.executeQuery("DESCRIBE " + tableName)) {
                    
                    while (colRs.next()) {
                        Map<String, Object> column = new HashMap<>();
                        column.put("field", colRs.getString("Field"));
                        column.put("type", colRs.getString("Type"));
                        column.put("null", colRs.getString("Null"));
                        column.put("key", colRs.getString("Key"));
                        column.put("default", colRs.getString("Default"));
                        column.put("extra", colRs.getString("Extra"));
                        columns.add(column);
                    }
                }
                table.put("columns", columns);
                tables.add(table);
            }
            
            response.put("status", "success");
            response.put("tables", tables);
            response.put("count", tables.size());
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération de la structure: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-stock-table")
    public ResponseEntity<Map<String, Object>> createStockTable() {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            // Créer la table stock_products
            String createTableSQL = """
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
                )
                """;
            
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
                
                // Créer les index
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_products_user_id ON stock_products(user_id)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_products_active ON stock_products(active)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_products_category ON stock_products(category)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_stock_products_created_at ON stock_products(created_at)");
                
                // Insérer des données de test
                String insertDataSQL = """
                    INSERT INTO stock_products (name, description, purchase_price, selling_price, stock_quantity, category, user_id) VALUES
                    ('Ventilateur Mural ROCH', 'Ventilateur avec télécommande', 35000.00, 45000.00, 15, 'Électroménager', 1),
                    ('MacBook Air', 'Ordinateur portable Apple', 750000.00, 850000.00, 3, 'Informatique', 1),
                    ('Smartphone Samsung', 'Téléphone portable', 95000.00, 120000.00, 0, 'Téléphonie', 1),
                    ('Écouteurs Bluetooth', 'Écouteurs sans fil', 18000.00, 25000.00, 8, 'Audio', 1),
                    ('Tablette iPad', 'Tablette tactile', 300000.00, 350000.00, 2, 'Informatique', 1)
                    ON DUPLICATE KEY UPDATE name = name
                    """;
                
                stmt.execute(insertDataSQL);
                
                response.put("status", "success");
                response.put("message", "Table stock_products créée avec succès et données de test insérées");
                
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la création de la table: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add-min-quantity-column")
    public ResponseEntity<Map<String, Object>> addMinQuantityColumn() {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            
            // Vérifier si la colonne existe déjà
            boolean columnExists = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("DESCRIBE products")) {
                
                while (rs.next()) {
                    if ("min_quantity".equals(rs.getString("Field"))) {
                        columnExists = true;
                        break;
                    }
                }
            }
            
            if (columnExists) {
                response.put("status", "info");
                response.put("message", "La colonne min_quantity existe déjà dans la table products");
                return ResponseEntity.ok(response);
            }
            
            // Ajouter la colonne min_quantity
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE products ADD COLUMN min_quantity INT NOT NULL DEFAULT 1");
                
                // Mettre à jour les produits existants
                stmt.execute("UPDATE products SET min_quantity = 1 WHERE min_quantity IS NULL");
                
                // Ajouter une contrainte pour s'assurer que min_quantity est positif
                stmt.execute("ALTER TABLE products ADD CONSTRAINT chk_min_quantity_positive CHECK (min_quantity > 0)");
                
                response.put("status", "success");
                response.put("message", "Colonne min_quantity ajoutée avec succès à la table products");
                
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de l'ajout de la colonne: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-existing-products-min-quantity")
    public ResponseEntity<Map<String, Object>> updateExistingProductsMinQuantity() {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            
            // Mettre à jour tous les produits existants pour avoir min_quantity = 1
            try (Statement stmt = conn.createStatement()) {
                int updatedRows = stmt.executeUpdate("UPDATE products SET min_quantity = 1 WHERE min_quantity IS NULL OR min_quantity = 0");
                
                response.put("status", "success");
                response.put("message", updatedRows + " produits mis à jour avec min_quantity = 1");
                
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fix-min-quantity-column")
    public ResponseEntity<Map<String, Object>> fixMinQuantityColumn() {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            
            // Modifier la colonne pour avoir une valeur par défaut
            try (Statement stmt = conn.createStatement()) {
                // Mettre à jour tous les produits existants qui ont min_quantity NULL
                stmt.execute("UPDATE products SET min_quantity = 1 WHERE min_quantity IS NULL");
                
                // Modifier la colonne pour avoir une valeur par défaut
                stmt.execute("ALTER TABLE products MODIFY COLUMN min_quantity INT NOT NULL DEFAULT 1");
                
                response.put("status", "success");
                response.put("message", "Colonne min_quantity corrigée avec valeur par défaut 1");
                
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la correction de la colonne: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-product-min-quantity")
    public ResponseEntity<Map<String, Object>> updateProductMinQuantity(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            Long productId = Long.parseLong(requestData.get("productId").toString());
            Integer minQuantity = Integer.parseInt(requestData.get("minQuantity").toString());
            
            if (minQuantity <= 0) {
                response.put("status", "error");
                response.put("message", "La quantité minimale doit être supérieure à 0");
                return ResponseEntity.ok(response);
            }
            
            try (PreparedStatement pstmt = conn.prepareStatement("UPDATE products SET min_quantity = ? WHERE id = ?")) {
                pstmt.setInt(1, minQuantity);
                pstmt.setLong(2, productId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    response.put("status", "success");
                    response.put("message", "Quantité minimale mise à jour avec succès");
                } else {
                    response.put("status", "error");
                    response.put("message", "Produit non trouvé");
                }
            }
            
        } catch (SQLException e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
}
