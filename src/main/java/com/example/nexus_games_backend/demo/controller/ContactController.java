package com.example.nexus_games_backend.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.nexus_games_backend.demo.dto.ContactMessageResponse;
import com.example.nexus_games_backend.demo.dto.ContactRequest;
import com.example.nexus_games_backend.demo.model.ContactMessage;
import com.example.nexus_games_backend.demo.service.ContactService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contact")
@Tag(name = "Contacto", description = "Enviar mensajes (público); leer y borrar mensajes solo ADMIN")
public class ContactController {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Envía un mensaje de contacto (público)")
    public Map<String, Object> send(@Valid @RequestBody ContactRequest request) {
        ContactMessage saved = service.save(request);
        return Map.of("id", saved.getId(), "status", "Mensaje recibido");
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Lista los mensajes recibidos (ADMIN)")
    public List<ContactMessageResponse> findAll() {
        return service.findAll().stream().map(ContactMessageResponse::from).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Elimina un mensaje (ADMIN)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
