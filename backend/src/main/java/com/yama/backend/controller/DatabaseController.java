package com.yama.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/database")
public class DatabaseController {
    
    @Autowired
    private DataSource dataSource;
    
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testDatabaseConnection() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Test de connexion simple
            Connection connection = dataSource.getConnection();
            Statement statement = connection.createStatement();
            
            // Test de connexion en comptant les tables
            ResultSet rs = statement.executeQuery("SHOW TABLES");
            int tableCount = 0;
            while (rs.next()) {
                tableCount++;
            }
            
            // Test de connexion en comptant les utilisateurs
            rs = statement.executeQuery("SELECT COUNT(*) as count FROM users");
            int userCount = 0;
            if (rs.next()) {
                userCount = rs.getInt("count");
            }
            
            // Test de connexion en comptant les produits
            rs = statement.executeQuery("SELECT COUNT(*) as count FROM products");
            int productCount = 0;
            if (rs.next()) {
                productCount = rs.getInt("count");
            }
            
            // Test de connexion en comptant les commandes
            rs = statement.executeQuery("SELECT COUNT(*) as count FROM orders");
            int orderCount = 0;
            if (rs.next()) {
                orderCount = rs.getInt("count");
            }
            
            connection.close();
            
            response.put("status", "success");
            response.put("message", "Connexion à la base de données réussie");
            response.put("database", "MySQL (XAMPP)");
            response.put("url", "localhost:3306/backend_db");
            response.put("statistics", Map.of(
                "tables", tableCount,
                "users", userCount,
                "products", productCount,
                "orders", orderCount
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur de connexion à la base de données: " + e.getMessage());
            response.put("database", "MySQL (XAMPP)");
            response.put("url", "localhost:3306/backend_db");
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getDatabaseStatus() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Vérifier la connexion
            Connection connection = dataSource.getConnection();
            connection.close();
            
            response.put("status", "connected");
            response.put("database", "MySQL (XAMPP)");
            response.put("url", "localhost:3306/backend_db");
            response.put("message", "Base de données opérationnelle");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "disconnected");
            response.put("message", "Impossible de se connecter à la base de données");
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
