package com.example.nexus_games_backend.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nexus_games_backend.demo.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
