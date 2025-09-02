package com.yama.backend.service;

import com.yama.backend.dto.AuthResponse;
import com.yama.backend.dto.ChangePasswordRequest;
import com.yama.backend.dto.LoginRequest;
import com.yama.backend.dto.RegisterRequest;
import com.yama.backend.model.User;
import com.yama.backend.repository.UserRepository;
import com.yama.backend.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String email = loginRequest.getEmail();
        String telephone = loginRequest.getTelephone();

        // Determine if user is logging in with username, email, or telephone
        String loginIdentifier;
        if (username != null && !username.trim().isEmpty()) {
            loginIdentifier = username;
        } else if (email != null && !email.trim().isEmpty()) {
            loginIdentifier = email;
        } else if (telephone != null && !telephone.trim().isEmpty()) {
            loginIdentifier = telephone;
        } else {
            loginIdentifier = null;
            throw new RuntimeException("Le nom d'utilisateur, l'email ou le téléphone est requis");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginIdentifier, loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        // Try to find user by username first, then by email, then by telephone
        User user = userRepository.findByUsername(loginIdentifier)
                .orElseGet(() -> userRepository.findByEmail(loginIdentifier)
                        .orElseGet(() -> userRepository.findByTelephone(loginIdentifier)
                                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"))));

        return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail(), user.getTelephone(), user.getRole().name());
    }

    public AuthResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà pris !");
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé !");
        }

        if (userRepository.existsByTelephone(registerRequest.getTelephone())) {
            throw new RuntimeException("Ce numéro de téléphone est déjà utilisé !");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setTelephone(registerRequest.getTelephone());
        user.setRole(User.Role.USER);

        User savedUser = userRepository.save(user);

        // Return a simple success response without JWT token
        // User needs to login separately to get the token
        return new AuthResponse("", savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getTelephone(), savedUser.getRole().name());
    }

    public void changePassword(ChangePasswordRequest request,
                               Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Le mot de passe actuel est incorrect");
        }

        if (request.getNewPassword().length() < 6) {
            throw new RuntimeException("Le nouveau mot de passe doit contenir au moins 6 caractères");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}