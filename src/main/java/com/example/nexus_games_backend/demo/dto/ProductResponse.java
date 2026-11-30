package com.example.nexus_games_backend.demo.dto;

import org.springframework.hateoas.server.core.Relation;

import com.example.nexus_games_backend.demo.model.Product;

/** Lo que la API entrega de un producto (la entidad JPA no sale directamente al cliente). */
@Relation(collectionRelation = "products", itemRelation = "product")
public record ProductResponse(Long id, String name, String description, Integer price, String image,
        String category) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getImage(), product.getCategory());
    }
}
