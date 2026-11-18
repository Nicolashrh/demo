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

/** Carga datos iniciales: los 3 productos de ejemplo del frontend y el usuario administrador. */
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
                    new Product(null, "Producto 1", "Descripción breve del producto 1.", 10000,
                            "https://xtremeplay.cl/wp-content/uploads/2023/01/TOYCOLGSM2417.jpg"),
                    new Product(null, "Producto 2", "Descripción breve del producto 2.", 10000,
                            "https://epicforge.cl/cdn/shop/files/furyu_noodle_stopper_cranenking_figure_-_frieren_frieren_beyond_journey_s_end__240919040020.jpg?v=1728077092&width=1024"),
                    new Product(null, "Producto 3", "Descripción breve del producto 3.", 10000,
                            "https://media3.nin-nin-game.com/81829/gabriel-dropout-satania-nendoroid-972-.jpg")));
        }
        String email = adminEmail.trim().toLowerCase();
        if (!users.existsByEmail(email)) {
            users.save(new AppUser(null, adminName, email, encoder.encode(adminPassword), Role.ADMIN));
        }
    }
}
