package com.yama.backend.service;

import com.yama.backend.dto.ProductRequest;
import com.yama.backend.model.Product;
import com.yama.backend.model.User;
import com.yama.backend.repository.ProductRepository;
import com.yama.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    public Product createProduct(ProductRequest productRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        Product product = new Product();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setMinQuantity(productRequest.getMinQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(productRequest.getImageUrl());
        product.setCreatedBy(user);
        
        return productRepository.save(product);
    }
    
    public Product createProductWithUpload(ProductRequest productRequest, MultipartFile imageFile) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String storedUrl = storeImageAndGetPublicUrl(imageFile);

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setMinQuantity(productRequest.getMinQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(storedUrl);
        product.setCreatedBy(user);

        return productRepository.save(product);
    }

    private String storeImageAndGetPublicUrl(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(directory);

        String original = imageFile.getOriginalFilename();
        String filename = System.currentTimeMillis() + "-" + (original == null ? "image" : original.replaceAll("[^a-zA-Z0-9._-]", "_"));
        Path target = directory.resolve(filename);
        Files.copy(imageFile.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return "/uploads/" + filename;
    }
    
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrueOrderByCreatedAtDesc(pageable);
    }
    
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryAndActiveTrue(category);
    }
    
    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable);
    }
    
    public Product updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Only allow update if user is admin or the creator of the product
        if (!user.getRole().equals(User.Role.ADMIN) && !product.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("You don't have permission to update this product");
        }
        
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setMinQuantity(productRequest.getMinQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(productRequest.getImageUrl());
        
        return productRepository.save(product);
    }
    
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Only allow delete if user is admin or the creator of the product
        if (!user.getRole().equals(User.Role.ADMIN) && !product.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("You don't have permission to delete this product");
        }
        
        product.setActive(false);
        productRepository.save(product);
    }
    
    public List<Product> getProductsByUser(Long userId) {
        return productRepository.findByCreatedByIdAndActiveTrue(userId);
    }
} 