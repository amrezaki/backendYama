-- phpMyAdmin SQL Dump
-- Backend Application Database
-- Version: 1.0
-- Host: localhost
-- Database: backend_db

-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `backend_db`
--
CREATE DATABASE IF NOT EXISTS `backend_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `backend_db`;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `username` varchar(50) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `first_name` varchar(100) DEFAULT NULL,
  `last_name` varchar(100) DEFAULT NULL,
  `role` enum('USER','ADMIN') DEFAULT 'USER',
  `enabled` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `stock_quantity` int(11) NOT NULL,
  `category` varchar(50) DEFAULT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `created_by` bigint(20) DEFAULT NULL,
  `active` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `idx_users_username` (`username`),
  ADD KEY `idx_users_email` (`email`);

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_products_name` (`name`),
  ADD KEY `idx_products_category` (`category`),
  ADD KEY `idx_products_created_by` (`created_by`),
  ADD KEY `idx_products_active` (`active`),
  ADD KEY `created_by` (`created_by`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `products`
--
ALTER TABLE `products`
  ADD CONSTRAINT `products_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `email`, `password`, `first_name`, `last_name`, `role`, `enabled`, `created_at`, `updated_at`) VALUES
(1, 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Admin', 'User', 'ADMIN', 1, '2024-01-01 00:00:00', '2024-01-01 00:00:00'),
(2, 'john_doe', 'john.doe@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'John', 'Doe', 'USER', 1, '2024-01-01 00:00:00', '2024-01-01 00:00:00'),
(3, 'jane_smith', 'jane.smith@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Jane', 'Smith', 'USER', 1, '2024-01-01 00:00:00', '2024-01-01 00:00:00'),
(4, 'bob_wilson', 'bob.wilson@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Bob', 'Wilson', 'USER', 1, '2024-01-01 00:00:00', '2024-01-01 00:00:00');

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`id`, `name`, `description`, `price`, `stock_quantity`, `category`, `image_url`, `created_at`, `updated_at`, `created_by`, `active`) VALUES
(1, 'iPhone 15 Pro', 'Latest iPhone with advanced camera system and A17 Pro chip', 999.99, 50, 'Electronics', 'https://example.com/iphone15pro.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 1, 1),
(2, 'MacBook Air M2', 'Lightweight laptop with M2 chip and all-day battery life', 1199.99, 30, 'Electronics', 'https://example.com/macbook-air-m2.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 1, 1),
(3, 'Samsung Galaxy S24', 'Android flagship with AI features and excellent camera', 899.99, 40, 'Electronics', 'https://example.com/galaxy-s24.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 2, 1),
(4, 'Nike Air Max 270', 'Comfortable running shoes with Air Max technology', 129.99, 100, 'Sports', 'https://example.com/nike-air-max-270.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 2, 1),
(5, 'Adidas Ultraboost 22', 'Premium running shoes with Boost midsole', 179.99, 75, 'Sports', 'https://example.com/adidas-ultraboost-22.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 3, 1),
(6, 'Sony WH-1000XM5', 'Wireless noise-canceling headphones', 349.99, 25, 'Electronics', 'https://example.com/sony-wh1000xm5.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 3, 1),
(7, 'Apple Watch Series 9', 'Smartwatch with health monitoring features', 399.99, 60, 'Electronics', 'https://example.com/apple-watch-series-9.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 1, 1),
(8, 'Canon EOS R6', 'Full-frame mirrorless camera for professionals', 2499.99, 15, 'Electronics', 'https://example.com/canon-eos-r6.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 4, 1),
(9, 'Yoga Mat Premium', 'Non-slip yoga mat for home workouts', 49.99, 200, 'Sports', 'https://example.com/yoga-mat-premium.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 4, 1),
(10, 'Wireless Charger', 'Fast wireless charging pad for smartphones', 29.99, 150, 'Electronics', 'https://example.com/wireless-charger.jpg', '2024-01-01 00:00:00', '2024-01-01 00:00:00', 2, 1);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */; 