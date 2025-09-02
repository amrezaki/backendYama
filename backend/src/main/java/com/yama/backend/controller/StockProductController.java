package com.yama.backend.controller;

import com.yama.backend.model.StockProduct;
import com.yama.backend.service.StockProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/stock")
public class StockProductController {
    
    @Autowired
    private StockProductService stockProductService;
    
    // Récupérer tous les produits de stock de l'utilisateur connecté
    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getMyStockProducts() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<StockProduct> products = stockProductService.getMyStockProducts();
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des produits: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Récupérer un produit de stock par ID
    @GetMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> getStockProductById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<StockProduct> product = stockProductService.getStockProductById(id);
            
            if (product.isPresent()) {
                response.put("status", "success");
                response.put("product", product.get());
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "Produit introuvable");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération du produit: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Créer un nouveau produit de stock
    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> createStockProduct(@RequestBody StockProduct stockProduct) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            StockProduct createdProduct = stockProductService.createStockProduct(stockProduct);
            response.put("status", "success");
            response.put("message", "Produit de stock créé avec succès");
            response.put("product", createdProduct);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la création du produit: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Mettre à jour un produit de stock
    @PutMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> updateStockProduct(@PathVariable Long id, @RequestBody StockProduct stockProduct) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            StockProduct updatedProduct = stockProductService.updateStockProduct(id, stockProduct);
            response.put("status", "success");
            response.put("message", "Produit de stock mis à jour avec succès");
            response.put("product", updatedProduct);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour du produit: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Mettre à jour le stock d'un produit
    @PutMapping("/products/{id}/stock")
    public ResponseEntity<Map<String, Object>> updateStockQuantity(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer newQuantity = request.get("stockQuantity");
            if (newQuantity == null) {
                response.put("status", "error");
                response.put("message", "La quantité de stock est requise");
                return ResponseEntity.badRequest().body(response);
            }
            
            StockProduct updatedProduct = stockProductService.updateStockQuantity(id, newQuantity);
            response.put("status", "success");
            response.put("message", "Stock mis à jour avec succès");
            response.put("product", updatedProduct);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la mise à jour du stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Vendre un produit
    @PostMapping("/products/{id}/sell")
    public ResponseEntity<Map<String, Object>> sellProduct(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer quantity = request.get("quantity");
            if (quantity == null || quantity <= 0) {
                response.put("status", "error");
                response.put("message", "La quantité de vente doit être positive");
                return ResponseEntity.badRequest().body(response);
            }
            
            StockProduct soldProduct = stockProductService.sellProduct(id, quantity);
            response.put("status", "success");
            response.put("message", quantity + " unité(s) vendue(s) avec succès");
            response.put("product", soldProduct);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la vente: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Supprimer un produit de stock
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Map<String, Object>> deleteStockProduct(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            stockProductService.deleteStockProduct(id);
            response.put("status", "success");
            response.put("message", "Produit de stock supprimé avec succès");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la suppression: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Rechercher des produits de stock
    @GetMapping("/products/search")
    public ResponseEntity<Map<String, Object>> searchStockProducts(@RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<StockProduct> products = stockProductService.searchStockProducts(keyword);
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            response.put("keyword", keyword);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la recherche: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Récupérer les produits en rupture de stock
    @GetMapping("/products/out-of-stock")
    public ResponseEntity<Map<String, Object>> getOutOfStockProducts() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<StockProduct> products = stockProductService.getOutOfStockProducts();
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Récupérer les produits avec stock faible
    @GetMapping("/products/low-stock")
    public ResponseEntity<Map<String, Object>> getLowStockProducts() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<StockProduct> products = stockProductService.getLowStockProducts();
            response.put("status", "success");
            response.put("products", products);
            response.put("count", products.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Obtenir les statistiques de stock
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStockStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            StockProductService.StockStatistics stats = stockProductService.getStockStatistics();
            response.put("status", "success");
            response.put("statistics", Map.of(
                "totalProducts", stats.getTotalProducts(),
                "totalStock", stats.getTotalStock(),
                "totalSold", stats.getTotalSold(),
                "totalRevenue", stats.getTotalRevenue(),
                "outOfStock", stats.getOutOfStock(),
                "lowStock", stats.getLowStock()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la récupération des statistiques: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}






