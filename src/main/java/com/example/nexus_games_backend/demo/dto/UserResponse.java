package com.example.nexus_games_backend.demo.dto;

import com.example.nexus_games_backend.demo.model.AppUser;
import com.example.nexus_games_backend.demo.model.Role;

public record UserResponse(Long id, String name, String email, Role role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
