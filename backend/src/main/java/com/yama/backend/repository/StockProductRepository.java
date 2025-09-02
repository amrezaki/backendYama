package com.yama.backend.repository;

import com.yama.backend.model.StockProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockProductRepository extends JpaRepository<StockProduct, Long> {
    
    // Récupérer tous les produits de stock actifs d'un utilisateur
    List<StockProduct> findByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
    
    // Récupérer les produits par catégorie pour un utilisateur
    List<StockProduct> findByUserIdAndCategoryAndActiveTrue(Long userId, String category);
    
    // Rechercher des produits par mot-clé pour un utilisateur
    @Query("SELECT sp FROM StockProduct sp WHERE sp.user.id = :userId AND sp.active = true AND " +
           "(LOWER(sp.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sp.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sp.category) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY sp.createdAt DESC")
    List<StockProduct> searchStockProductsByUser(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    // Compter les produits actifs d'un utilisateur
    long countByUserIdAndActiveTrue(Long userId);
    
    // Compter les produits en rupture de stock pour un utilisateur
    long countByUserIdAndStockQuantityAndActiveTrue(Long userId, Integer stockQuantity);
    
    // Récupérer les produits en rupture de stock pour un utilisateur
    List<StockProduct> findByUserIdAndStockQuantityAndActiveTrueOrderByCreatedAtDesc(Long userId, Integer stockQuantity);
    
    // Récupérer les produits avec stock faible (≤ 5) pour un utilisateur
    @Query("SELECT sp FROM StockProduct sp WHERE sp.user.id = :userId AND sp.stockQuantity <= 5 AND sp.active = true ORDER BY sp.createdAt DESC")
    List<StockProduct> findLowStockProductsByUser(@Param("userId") Long userId);
}






