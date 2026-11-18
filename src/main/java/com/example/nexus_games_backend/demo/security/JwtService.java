package com.example.nexus_games_backend.demo.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.nexus_games_backend.demo.model.AppUser;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Genera y verifica tokens JWT firmados con HMAC-SHA256. */
@Service
public class JwtService {

    private static final String TYPE_CLAIM = "type";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final Duration accessDuration;
    private final Duration refreshDuration;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-minutes}") long accessMinutes,
            @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessDuration = Duration.ofMinutes(accessMinutes);
        this.refreshDuration = Duration.ofDays(refreshDays);
    }

    public String generateAccessToken(AppUser user) {
        return build(user, ACCESS, accessDuration);
    }

    public String generateRefreshToken(AppUser user) {
        return build(user, REFRESH, refreshDuration);
    }

    /** Devuelve el correo (subject) si el token es válido y es de acceso; si no, lanza JwtException. */
    public String validateAccessToken(String token) {
        return validate(token, ACCESS);
    }

    /** Devuelve el correo (subject) si el token es válido y es de renovación; si no, lanza JwtException. */
    public String validateRefreshToken(String token) {
        return validate(token, REFRESH);
    }

    private String build(AppUser user, String type, Duration duration) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .claim(TYPE_CLAIM, type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + duration.toMillis()))
                .signWith(key)
                .compact();
    }

    private String validate(String token, String expectedType) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (!expectedType.equals(claims.get(TYPE_CLAIM, String.class))) {
            throw new JwtException("Tipo de token incorrecto");
        }
        return claims.getSubject();
    }
}
