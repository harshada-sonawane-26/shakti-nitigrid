package com.shakti.nitigrid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Creates the admin account on startup if it does not exist yet. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;

    @Value("${shakti.admin.email:admin@shakti.com}")
    private String adminEmail;

    @Value("${shakti.admin.password:Admin@123}")
    private String adminPassword;

    public AdminSeeder(UserRepository users) {
        this.users = users;
    }

    @Override
    public void run(String... args) {
        User admin = users.findByEmail(adminEmail.toLowerCase()).orElseGet(User::new);
        boolean isNew = admin.getId() == null;
        if (isNew) {
            admin.setName("Admin");
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPasswordHash(new BCryptPasswordEncoder().encode(adminPassword));
            admin.setToken(UUID.randomUUID().toString());
        }
        admin.setRole("ADMIN");
        users.save(admin);
        if (isNew) {
            System.out.println(">>> Admin account created: " + adminEmail);
        }
    }
}
