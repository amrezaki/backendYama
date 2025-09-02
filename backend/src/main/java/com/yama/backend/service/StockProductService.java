package com.yama.backend.service;

import com.yama.backend.model.StockProduct;
import com.yama.backend.model.User;
import com.yama.backend.repository.StockProductRepository;
import com.yama.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class StockProductService {
    
    @Autowired
    private StockProductRepository stockProductRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Créer un nouveau produit de stock
    public StockProduct createStockProduct(StockProduct stockProduct) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        stockProduct.setUser(user);
        return stockProductRepository.save(stockProduct);
    }
    
    // Récupérer tous les produits de stock de l'utilisateur connecté
    public List<StockProduct> getMyStockProducts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        return stockProductRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId());
    }
    
    // Récupérer les produits de stock d'un utilisateur spécifique (pour les admins)
    public List<StockProduct> getStockProductsByUserId(Long userId) {
        return stockProductRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId);
    }
    
    // Récupérer un produit de stock par ID
    public Optional<StockProduct> getStockProductById(Long id) {
        return stockProductRepository.findById(id);
    }
    
    // Mettre à jour un produit de stock
    public StockProduct updateStockProduct(Long id, StockProduct updatedProduct) {
        StockProduct existingProduct = stockProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit de stock introuvable"));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Vérifier que l'utilisateur est propriétaire du produit ou admin
        if (!user.getRole().equals(User.Role.ADMIN) && !existingProduct.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Vous n'avez pas la permission de modifier ce produit");
        }
        
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPurchasePrice(updatedProduct.getPurchasePrice());
        existingProduct.setSellingPrice(updatedProduct.getSellingPrice());
        existingProduct.setStockQuantity(updatedProduct.getStockQuantity());
        existingProduct.setCategory(updatedProduct.getCategory());
        
        return stockProductRepository.save(existingProduct);
    }
    
    // Mettre à jour le stock d'un produit
    public StockProduct updateStockQuantity(Long id, Integer newQuantity) {
        StockProduct product = stockProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit de stock introuvable"));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Vérifier que l'utilisateur est propriétaire du produit ou admin
        if (!user.getRole().equals(User.Role.ADMIN) && !product.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Vous n'avez pas la permission de modifier ce produit");
        }
        
        product.setStockQuantity(newQuantity);
        return stockProductRepository.save(product);
    }
    
    // Vendre un produit (diminuer le stock et augmenter les ventes)
    public StockProduct sellProduct(Long id, Integer quantity) {
        StockProduct product = stockProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit de stock introuvable"));
        
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Stock insuffisant pour cette vente");
        }
        
        // Mettre à jour le stock
        product.setStockQuantity(product.getStockQuantity() - quantity);
        
        // Mettre à jour les ventes totales
        product.setTotalSold(product.getTotalSold() + quantity);
        
        // Mettre à jour les revenus totaux
        BigDecimal revenue = product.getSellingPrice().multiply(BigDecimal.valueOf(quantity));
        product.setTotalRevenue(product.getTotalRevenue().add(revenue));
        
        return stockProductRepository.save(product);
    }
    
    // Supprimer un produit de stock (soft delete)
    public void deleteStockProduct(Long id) {
        StockProduct product = stockProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit de stock introuvable"));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Vérifier que l'utilisateur est propriétaire du produit ou admin
        if (!user.getRole().equals(User.Role.ADMIN) && !product.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Vous n'avez pas la permission de supprimer ce produit");
        }
        
        product.setActive(false);
        stockProductRepository.save(product);
    }
    
    // Rechercher des produits de stock
    public List<StockProduct> searchStockProducts(String keyword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        return stockProductRepository.searchStockProductsByUser(user.getId(), keyword);
    }
    
    // Récupérer les produits en rupture de stock
    public List<StockProduct> getOutOfStockProducts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        return stockProductRepository.findByUserIdAndStockQuantityAndActiveTrueOrderByCreatedAtDesc(user.getId(), 0);
    }
    
    // Récupérer les produits avec stock faible
    public List<StockProduct> getLowStockProducts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        return stockProductRepository.findLowStockProductsByUser(user.getId());
    }
    
    // Obtenir les statistiques de stock pour l'utilisateur
    public StockStatistics getStockStatistics() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        List<StockProduct> products = stockProductRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId());
        
        int totalProducts = products.size();
        int totalStock = products.stream().mapToInt(StockProduct::getStockQuantity).sum();
        int totalSold = products.stream().mapToInt(StockProduct::getTotalSold).sum();
        BigDecimal totalRevenue = products.stream()
                .map(StockProduct::getTotalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int outOfStock = (int) stockProductRepository.countByUserIdAndStockQuantityAndActiveTrue(user.getId(), 0);
        int lowStock = stockProductRepository.findLowStockProductsByUser(user.getId()).size();
        
        return new StockStatistics(totalProducts, totalStock, totalSold, totalRevenue, outOfStock, lowStock);
    }
    
    // Classe interne pour les statistiques
    public static class StockStatistics {
        private final int totalProducts;
        private final int totalStock;
        private final int totalSold;
        private final BigDecimal totalRevenue;
        private final int outOfStock;
        private final int lowStock;
        
        public StockStatistics(int totalProducts, int totalStock, int totalSold, 
                             BigDecimal totalRevenue, int outOfStock, int lowStock) {
            this.totalProducts = totalProducts;
            this.totalStock = totalStock;
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
            this.outOfStock = outOfStock;
            this.lowStock = lowStock;
        }
        
        // Getters
        public int getTotalProducts() { return totalProducts; }
        public int getTotalStock() { return totalStock; }
        public int getTotalSold() { return totalSold; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public int getOutOfStock() { return outOfStock; }
        public int getLowStock() { return lowStock; }
    }
}






