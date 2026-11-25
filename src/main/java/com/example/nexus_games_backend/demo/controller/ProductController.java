package com.example.nexus_games_backend.demo.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.example.nexus_games_backend.demo.assembler.ProductModelAssembler;
import com.example.nexus_games_backend.demo.dto.ProductPatchRequest;
import com.example.nexus_games_backend.demo.dto.ProductRequest;
import com.example.nexus_games_backend.demo.dto.ProductResponse;
import com.example.nexus_games_backend.demo.model.Product;
import com.example.nexus_games_backend.demo.model.ProductImage;
import com.example.nexus_games_backend.demo.repository.ProductImageRepository;
import com.example.nexus_games_backend.demo.repository.ProductRepository;
import com.example.nexus_games_backend.demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.Duration;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/products")
@Tag(
    name = "Productos",
    description = "Catálogo: lectura pública; crear, editar y borrar solo ADMIN"
)
public class ProductController {

    private final ProductService service;
    private final ProductModelAssembler assembler;

    public ProductController(
        ProductService service,
        ProductModelAssembler assembler
    ) {
        this.service = service;
        this.assembler = assembler;
    }

    @GetMapping
    @Operation(summary = "Lista todos los productos con sus links (público)")
    public CollectionModel<EntityModel<ProductResponse>> findAll() {
        return assembler
            .toCollectionModel(service.findAll())
            .add(
                linkTo(
                    methodOn(ProductController.class).findAll()
                ).withSelfRel()
            );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un producto por id (público)")
    public EntityModel<ProductResponse> findById(@PathVariable Long id) {
        return assembler.toModel(service.findById(id));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crea un producto (ADMIN)")
    public ResponseEntity<EntityModel<ProductResponse>> create(
        @Valid @RequestBody ProductRequest request
    ) {
        EntityModel<ProductResponse> model = assembler.toModel(
            service.create(request)
        );
        return ResponseEntity.created(
            model.getRequiredLink(IanaLinkRelations.SELF).toUri()
        ).body(model);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualiza un producto (ADMIN)")
    public EntityModel<ProductResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody ProductRequest request
    ) {
        return assembler.toModel(service.update(id, request));
    }

    @PatchMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Actualiza solo los campos enviados de un producto (ADMIN)"
    )
    public EntityModel<ProductResponse> patch(
        @PathVariable Long id,
        @Valid @RequestBody ProductPatchRequest request
    ) {
        return assembler.toModel(service.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Elimina un producto (ADMIN)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
