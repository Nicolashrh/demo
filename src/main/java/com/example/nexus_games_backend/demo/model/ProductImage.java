package com.example.nexus_games_backend.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@NoArgsConstructor
public class ProductImage {

    @Id
    private Long productId; // mismo id que el producto

    @Column(nullable = false, length = 100)
    private String contentType;

    // En PostgreSQL (Neon) queda como bytea; el length también evita que MySQL use un varbinary(255)
    @Column(nullable = false, length = 5_242_880)
    private byte[] data;
}
