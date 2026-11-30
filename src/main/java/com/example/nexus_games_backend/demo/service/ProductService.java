package com.example.nexus_games_backend.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.nexus_games_backend.demo.dto.ProductPatchRequest;
import com.example.nexus_games_backend.demo.dto.ProductRequest;
import com.example.nexus_games_backend.demo.model.Product;
import com.example.nexus_games_backend.demo.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Product create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return repository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = findById(id);
        apply(product, request);
        return repository.save(product);
    }

    /** Actualiza solo los campos que vienen distintos de null (PATCH). */
    public Product patch(Long id, ProductPatchRequest request) {
        Product product = findById(id);
        if (request.name() != null) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.image() != null) {
            product.setImage(request.image());
        }
        if (request.category() != null) {
            product.setCategory(request.category());
        }
        return repository.save(product);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private void apply(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImage(request.image());
        product.setCategory(request.category());
    }
}
