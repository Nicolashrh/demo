package com.example.nexus_games_backend.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.nexus_games_backend.demo.dto.AuthResponse;
import com.example.nexus_games_backend.demo.dto.LoginRequest;
import com.example.nexus_games_backend.demo.dto.RefreshRequest;
import com.example.nexus_games_backend.demo.dto.RegisterRequest;
import com.example.nexus_games_backend.demo.dto.UserResponse;
import com.example.nexus_games_backend.demo.model.AppUser;
import com.example.nexus_games_backend.demo.model.Role;
import com.example.nexus_games_backend.demo.repository.UserRepository;
import com.example.nexus_games_backend.demo.security.JwtService;

import io.jsonwebtoken.JwtException;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Todo registro público crea un USER. El rol ADMIN nunca se asigna desde el cliente. */
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        AppUser user = new AppUser(null, request.name().trim(), email, encoder.encode(request.password()), Role.USER);
        return tokensFor(users.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmail(normalize(request.email()))
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return tokensFor(user);
    }

    /** Renueva el par de tokens a partir de un refresh token válido. */
    public AuthResponse refresh(RefreshRequest request) {
        try {
            String email = jwt.validateRefreshToken(request.refreshToken());
            AppUser user = users.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
            return tokensFor(user);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado");
        }
    }

    public UserResponse me(String email) {
        return users.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    private AuthResponse tokensFor(AppUser user) {
        return AuthResponse.of(jwt.generateAccessToken(user), jwt.generateRefreshToken(user), UserResponse.from(user));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
