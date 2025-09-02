package com.yama.backend.repository;

import com.yama.backend.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Compter les commandes par statut
     */
    long countByStatus(String status);
    
    /**
     * Trouver toutes les commandes d'un utilisateur
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Trouver toutes les commandes par statut
     */
    List<Order> findAllByStatus(String status);
    
    /**
     * Trouver les commandes récentes (limitées)
     */
    List<Order> findTop10ByOrderByOrderDateDesc();
}
