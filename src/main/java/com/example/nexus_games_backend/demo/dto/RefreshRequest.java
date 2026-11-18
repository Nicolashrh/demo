package com.example.nexus_games_backend.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank(message = "El refresh token es obligatorio") String refreshToken) {
}
