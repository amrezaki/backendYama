package com.yama.backend.service;

import com.yama.backend.model.User;
import com.yama.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    
    @Autowired
    private UserRepository userRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'id: " + id));
    }
    
    public void updateUserRole(Long userId, User.Role role) {
        User user = getUserById(userId);
        
        // Prevent admin from changing their own role
        if (user.getRole() == User.Role.ADMIN) {
            throw new RuntimeException("Cannot modify admin role");
        }
        
        user.setRole(role);
        userRepository.save(user);
    }
    
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        
        // Prevent admin from deleting themselves
        if (user.getRole() == User.Role.ADMIN) {
            throw new RuntimeException("Cannot delete admin user");
        }
        
        userRepository.delete(user);
    }
    
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long adminUsers = userRepository.countByRole(User.Role.ADMIN);
        long regularUsers = userRepository.countByRole(User.Role.USER);
        
        stats.put("totalUsers", totalUsers);
        stats.put("adminUsers", adminUsers);
        stats.put("regularUsers", regularUsers);
        
        return stats;
    }
}
