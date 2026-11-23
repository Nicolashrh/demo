package com.example.nexus_games_backend.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.nexus_games_backend.demo.dto.AuthResponse;
import com.example.nexus_games_backend.demo.dto.LoginRequest;
import com.example.nexus_games_backend.demo.dto.RefreshRequest;
import com.example.nexus_games_backend.demo.dto.RegisterRequest;
import com.example.nexus_games_backend.demo.model.AppUser;
import com.example.nexus_games_backend.demo.model.Role;
import com.example.nexus_games_backend.demo.repository.UserRepository;
import com.example.nexus_games_backend.demo.security.JwtService;

import io.jsonwebtoken.JwtException;

/** Prueba unitaria de la lógica de autenticación: repositorio, encoder y JwtService simulados. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private AuthService service;

    private AppUser existingUser() {
        return new AppUser(1L, "Ana", "ana@mail.com", "HASH", Role.USER);
    }

    @Test
    void register_creaUsuarioConRolUserContrasenaEncriptadaYTokens() {
        when(users.existsByEmail("ana@mail.com")).thenReturn(false);
        when(encoder.encode("clave12345")).thenReturn("HASH");
        when(users.save(any(AppUser.class))).thenAnswer(inv -> {
            AppUser u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwt.generateAccessToken(any(AppUser.class))).thenReturn("access-token");
        when(jwt.generateRefreshToken(any(AppUser.class))).thenReturn("refresh-token");

        AuthResponse response = service.register(new RegisterRequest("Ana", "  Ana@Mail.com ", "clave12345"));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@mail.com");   // se normaliza
        assertThat(captor.getValue().getPassword()).isEqualTo("HASH");        // nunca texto plano
        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);         // el cliente no puede elegir ADMIN
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void register_conCorreoYaRegistradoLanzaConflict() {
        when(users.existsByEmail("ana@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("Ana", "ana@mail.com", "clave12345")))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.CONFLICT);
        verify(users, never()).save(any(AppUser.class));
    }

    @Test
    void login_conCredencialesCorrectasDevuelveTokens() {
        when(users.findByEmail("ana@mail.com")).thenReturn(Optional.of(existingUser()));
        when(encoder.matches("clave12345", "HASH")).thenReturn(true);
        when(jwt.generateAccessToken(any(AppUser.class))).thenReturn("access-token");
        when(jwt.generateRefreshToken(any(AppUser.class))).thenReturn("refresh-token");

        AuthResponse response = service.login(new LoginRequest("ana@mail.com", "clave12345"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.user().email()).isEqualTo("ana@mail.com");
        assertThat(response.user().role()).isEqualTo(Role.USER);
    }

    @Test
    void login_conContrasenaIncorrectaLanzaUnauthorized() {
        when(users.findByEmail("ana@mail.com")).thenReturn(Optional.of(existingUser()));
        when(encoder.matches("mala", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@mail.com", "mala")))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }

    @Test
    void login_conUsuarioInexistenteLanzaUnauthorized() {
        when(users.findByEmail("nadie@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@mail.com", "clave12345")))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }

    @Test
    void refresh_conTokenValidoEntregaUnNuevoParDeTokens() {
        when(jwt.validateRefreshToken("refresh-viejo")).thenReturn("ana@mail.com");
        when(users.findByEmail("ana@mail.com")).thenReturn(Optional.of(existingUser()));
        when(jwt.generateAccessToken(any(AppUser.class))).thenReturn("access-nuevo");
        when(jwt.generateRefreshToken(any(AppUser.class))).thenReturn("refresh-nuevo");

        AuthResponse response = service.refresh(new RefreshRequest("refresh-viejo"));

        assertThat(response.accessToken()).isEqualTo("access-nuevo");
        assertThat(response.refreshToken()).isEqualTo("refresh-nuevo");
    }

    @Test
    void refresh_conTokenInvalidoLanzaUnauthorized() {
        when(jwt.validateRefreshToken("malo")).thenThrow(new JwtException("token inválido"));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("malo")))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }
}
