package com.yama.backend.controller;

import com.yama.backend.dto.OrderRequest;
import com.yama.backend.model.Order;
import com.yama.backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public/orders")
public class PublicOrderController {
    
    @Autowired
    private OrderService orderService;
    
    // Créer une nouvelle commande (authentification requise)
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            Order order = orderService.createOrder(orderRequest, username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Commande créée avec succès");
            response.put("orderId", order.getId());
            response.put("order", order);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Erreur lors de la création de la commande: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Récupérer les commandes de l'utilisateur connecté
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            List<Order> orders = orderService.getOrdersByUser(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Erreur lors de la récupération des commandes: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Récupérer une commande spécifique
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable Long orderId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            return orderService.getOrderById(orderId)
                    .map(order -> {
                        // Vérifier que la commande appartient à l'utilisateur connecté
                        if (order.getUserId().equals(orderService.getOrdersByUser(username).get(0).getUserId())) {
                            Map<String, Object> response = new HashMap<>();
                            response.put("success", true);
                            response.put("order", order);
                            return ResponseEntity.ok(response);
                        } else {
                            Map<String, Object> response = new HashMap<>();
                            response.put("success", false);
                            response.put("message", "Accès non autorisé à cette commande");
                            return ResponseEntity.status(403).body(response);
                        }
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Erreur lors de la récupération de la commande: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}


