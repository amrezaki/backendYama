package com.yama.backend.service;

import com.yama.backend.model.User;
import com.yama.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find user by username first, then by email, then by telephone
        User user = userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.findByEmail(username)
                        .orElseGet(() -> userRepository.findByTelephone(username)
                                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable avec nom d'utilisateur/email/téléphone: " + username))));
        
        return user;
    }
} 