package com.example.nexus_games_backend.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.nexus_games_backend.demo.dto.ContactRequest;
import com.example.nexus_games_backend.demo.model.ContactMessage;
import com.example.nexus_games_backend.demo.repository.ContactMessageRepository;

@Service
public class ContactService {

    private final ContactMessageRepository repository;

    public ContactService(ContactMessageRepository repository) {
        this.repository = repository;
    }

    public ContactMessage save(ContactRequest request) {
        ContactMessage message = new ContactMessage();
        message.setName(request.name());
        message.setEmail(request.email());
        message.setMensaje(request.mensaje());
        return repository.save(message);
    }

    public List<ContactMessage> findAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        ContactMessage message = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mensaje no encontrado"));
        repository.delete(message);
    }
}
