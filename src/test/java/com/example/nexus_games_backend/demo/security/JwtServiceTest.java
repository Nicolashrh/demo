package com.example.nexus_games_backend.demo.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.nexus_games_backend.demo.model.AppUser;
import com.example.nexus_games_backend.demo.model.Role;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

/** Prueba unitaria de JwtService con claves reales: generación y verificación segura de tokens. */
class JwtServiceTest {

    private static final String SECRET =
        "secreto-de-prueba-con-mas-de-32-caracteres-123456";

    private final JwtService jwt = new JwtService(SECRET, 15, 7);
    private final AppUser user = new AppUser(
        1L,
        "Ana",
        "ana@mail.com",
        "HASH",
        Role.ADMIN
    );

    @Test
    void tokenDeAccesoValidoEntregaElCorreoDelUsuario() {
        String token = jwt.generateAccessToken(user);

        assertThat(jwt.validateAccessToken(token)).isEqualTo("ana@mail.com");
    }

    @Test
    void tokenDeRenovacionValidoEntregaElCorreoDelUsuario() {
        String token = jwt.generateRefreshToken(user);

        assertThat(jwt.validateRefreshToken(token)).isEqualTo("ana@mail.com");
    }

    @Test
    void unRefreshTokenNoSirveComoTokenDeAcceso() {
        String refresh = jwt.generateRefreshToken(user);

        assertThatThrownBy(() -> jwt.validateAccessToken(refresh)).isInstanceOf(
            JwtException.class
        );
    }

    @Test
    void unAccessTokenNoSirveParaRenovar() {
        String access = jwt.generateAccessToken(user);

        assertThatThrownBy(() -> jwt.validateRefreshToken(access)).isInstanceOf(
            JwtException.class
        );
    }

    @Test
    void tokenAlteradoEsRechazado() {
        String token = jwt.generateAccessToken(user);
        String[] partes = token.split("\\.");

        // Se cambia un carácter del payload: la firma ya no coincide
        String payload = partes[1];
        char original = payload.charAt(5);
        char distinto = original == 'A' ? 'B' : 'A';
        String alterado =
            partes[0] +
            "." +
            payload.substring(0, 5) +
            distinto +
            payload.substring(6) +
            "." +
            partes[2];

        assertThatThrownBy(() ->
            jwt.validateAccessToken(alterado)
        ).isInstanceOf(JwtException.class);
    }
    

    @Test
    void tokenFirmadoConOtraClaveEsRechazado() {
        JwtService otro = new JwtService(
            "otra-clave-distinta-con-mas-de-32-caracteres-999999",
            15,
            7
        );
        String tokenAjeno = otro.generateAccessToken(user);

        assertThatThrownBy(() ->
            jwt.validateAccessToken(tokenAjeno)
        ).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenExpiradoEsRechazado() {
        JwtService yaExpirado = new JwtService(SECRET, -1, 7); // duración negativa: nace vencido
        String token = yaExpirado.generateAccessToken(user);

        assertThatThrownBy(() -> jwt.validateAccessToken(token)).isInstanceOf(
            JwtException.class
        );
    }
}
