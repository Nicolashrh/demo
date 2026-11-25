package com.example.nexus_games_backend.demo.repository;

import com.example.nexus_games_backend.demo.model.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository
    extends JpaRepository<ProductImage, Long> {}
