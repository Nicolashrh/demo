package com.example.nexus_games_backend.demo.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Para PATCH: todos los campos son opcionales; solo se modifican los que vienen en el JSON. */
public record ProductPatchRequest(
        @Size(min = 1, max = 150, message = "El nombre no puede estar vacío ni superar los 150 caracteres")
        String name,

        @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
        String description,

        @Positive(message = "El precio debe ser mayor a 0")
        Integer price,

        @Size(max = 1000, message = "La URL de la imagen es demasiado larga")
        String image,

        @Size(max = 60, message = "La categoría no puede superar los 60 caracteres")
        String category) {
}
