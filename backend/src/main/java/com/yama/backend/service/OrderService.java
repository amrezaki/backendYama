package com.yama.backend.service;

import com.yama.backend.dto.OrderRequest;
import com.yama.backend.model.Order;
import com.yama.backend.model.Product;
import com.yama.backend.model.User;
import com.yama.backend.repository.OrderRepository;
import com.yama.backend.repository.ProductRepository;
import com.yama.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    // Créer une nouvelle commande
    @Transactional
    public Order createOrder(OrderRequest orderRequest, String username) {
        // Récupérer l'utilisateur
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        // Récupérer le produit
        Product product = productRepository.findById(orderRequest.getProductId())
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        
        // Vérifier le stock
        if (product.getStockQuantity() < orderRequest.getQuantity()) {
            throw new RuntimeException("Stock insuffisant pour ce produit");
        }
        
        // Créer la commande
        Order order = new Order();
        order.setUserId(user.getId());
        order.setProductId(product.getId());
        order.setQuantity(orderRequest.getQuantity());
        order.setTotalAmount(orderRequest.getTotalAmount());
        order.setStatus("En cours");
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress(orderRequest.getShippingAddress());
        order.setNotes(orderRequest.getNotes());
        
        // Sauvegarder la commande
        Order savedOrder = orderRepository.save(order);
        
        // Mettre à jour le stock
        product.setStockQuantity(product.getStockQuantity() - orderRequest.getQuantity());
        productRepository.save(product);
        
        return savedOrder;
    }
    
    // Récupérer toutes les commandes
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    // Récupérer les commandes d'un utilisateur
    public List<Order> getOrdersByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return orderRepository.findByUserId(user.getId());
    }
    
    // Récupérer une commande par ID
    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }
    
    // Mettre à jour le statut d'une commande
    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    // Supprimer une commande
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        
        // Restaurer le stock si la commande est annulée
        if ("CANCELLED".equals(order.getStatus()) || "En cours".equals(order.getStatus())) {
            Product product = productRepository.findById(order.getProductId())
                    .orElse(null);
            if (product != null) {
                product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
                productRepository.save(product);
            }
        }
        
        orderRepository.delete(order);
    }
    
    // Obtenir les statistiques des commandes
    public long getTotalOrders() {
        return orderRepository.count();
    }
    
    public long getOrdersByStatus(String status) {
        return orderRepository.countByStatus(status);
    }
}


