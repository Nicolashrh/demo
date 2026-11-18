package com.example.nexus_games_backend.demo.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.example.nexus_games_backend.demo.controller.ProductController;
import com.example.nexus_games_backend.demo.dto.ProductResponse;
import com.example.nexus_games_backend.demo.model.Product;

/** Convierte un Product en un recurso HATEOAS: el DTO de respuesta más sus links. */
@Component
public class ProductModelAssembler implements RepresentationModelAssembler<Product, EntityModel<ProductResponse>> {

    @Override
    public EntityModel<ProductResponse> toModel(Product product) {
        return EntityModel.of(ProductResponse.from(product),
                linkTo(methodOn(ProductController.class).findById(product.getId())).withSelfRel(),
                linkTo(methodOn(ProductController.class).findAll()).withRel("products"));
    }
}
