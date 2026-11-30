package com.example.nexus_games_backend.demo.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.nexus_games_backend.demo.model.AppUser;
import com.example.nexus_games_backend.demo.model.Product;
import com.example.nexus_games_backend.demo.model.Role;
import com.example.nexus_games_backend.demo.repository.ProductRepository;
import com.example.nexus_games_backend.demo.repository.UserRepository;

/** Carga datos iniciales: el catálogo inicial de juegos del frontend y el usuario administrador. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository products;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(ProductRepository products, UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin.name}") String adminName,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword) {
        this.products = products;
        this.users = users;
        this.encoder = encoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (products.count() == 0) {
            products.saveAll(List.of(
                    new Product(null, "RE4 REMAKE", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "/images/RE4.webp", "Acción"),
                    new Product(null, "ASSASSINS CREED SHADOWS", "Actualmente lo tenemos disponible para PC", 25000, "/images/ASSCRES.webp", "Acción"),
                    new Product(null, "BATMAN: ARKHAM KNIGHT", "Actualmente lo tenemos disponible para PC", 25000, "/images/bats-WEB.webp", "Acción"),
                    new Product(null, "MARVEL SPIDER-MAN", "Actualmente lo tenemos disponible para PC/PS", 25000, "/images/spider.webp", "Acción"),
                    new Product(null, "ELDEN RING", "Actualmente lo tenemos disponible para PC/PS", 25000, "/images/ELDEN-WEB.webp", "Soulslike"),
                    new Product(null, "BLOODBORNE", "Actualmente lo tenemos disponible para PS", 25000, "/images/BLOOD-WEB.webp", "Soulslike"),
                    new Product(null, "HOLLOW KNIGHT SILKSONG", "Actualmente lo tenemos disponible para PC/PS/SWITCH", 25000, "/images/SILK-WEB.webp", "Soulslike"),
                    new Product(null, "PRAGMATA", "Actualmente lo tenemos disponible para PC/PS", 25000, "/images/Pragmata.webp", "Soulslike"),
                    new Product(null, "SILENT HILL 2", "Actualmente lo tenemos disponible para PC/PS", 25000, "/images/Silent hill.webp", "Survival horror"),
                    new Product(null, "THE LAST OF US", "Actualmente lo tenemos disponible para PC", 25000, "/images/TLOU-WEB.webp", "Survival horror"),
                    new Product(null, "DETROIT: BECOME HUMAN", "Actualmente lo tenemos disponible para PC/PS", 25000, "/images/DETROIT-WEB.webp", "Horror"),
                    new Product(null, "MORTAL KOMBAT X", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "/images/images.webp", "Horror"),
                    new Product(null, "FIFA 27", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "/images/FIFA 27.webp", "Deportes"),
                    new Product(null, "GTA IV", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "/images/GTA 4.webp", "Deportes"),
                    new Product(null, "PEAK", "Actualmente lo tenemos disponible para PC/PS/SWITCH", 25000, "/images/peak-5972991.webp", "Aventura"),
                    new Product(null, "SHENMUE", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=600", "Mundo abierto"),
                    new Product(null, "SHENMUE II", "Actualmente lo tenemos disponible para PC/PS/XBOX", 25000, "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=600", "Mundo abierto")));
        }
        String email = adminEmail.trim().toLowerCase();
        if (!users.existsByEmail(email)) {
            users.save(new AppUser(null, adminName, email, encoder.encode(adminPassword), Role.ADMIN));
        }
    }
}
