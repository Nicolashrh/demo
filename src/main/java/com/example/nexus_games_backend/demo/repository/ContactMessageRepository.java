package com.example.nexus_games_backend.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nexus_games_backend.demo.model.ContactMessage;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
}
