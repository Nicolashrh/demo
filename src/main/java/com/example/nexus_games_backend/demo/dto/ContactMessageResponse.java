package com.example.nexus_games_backend.demo.dto;

import java.time.LocalDateTime;

import com.example.nexus_games_backend.demo.model.ContactMessage;

public record ContactMessageResponse(Long id, String name, String email, String mensaje, LocalDateTime createdAt) {

    public static ContactMessageResponse from(ContactMessage message) {
        return new ContactMessageResponse(message.getId(), message.getName(), message.getEmail(),
                message.getMensaje(), message.getCreatedAt());
    }
}
