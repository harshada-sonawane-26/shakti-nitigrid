package com.shakti.nitigrid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users) {
        this.users = users;
    }

    public record RegisterRequest(String name, String email, String password) {}
    public record LoginRequest(String email, String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.name() == null || req.name().isBlank())
            return error(HttpStatus.BAD_REQUEST, "Name is required");
        if (req.email() == null || !req.email().contains("@"))
            return error(HttpStatus.BAD_REQUEST, "Enter a valid email");
        if (req.password() == null || req.password().length() < 6)
            return error(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters");

        String email = req.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent())
            return error(HttpStatus.CONFLICT, "Email already registered");

        User u = new User();
        u.setName(req.name().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setCoins(50); // welcome bonus
        u.setToken(UUID.randomUUID().toString());
        users.save(u);
        return ResponseEntity.ok(Map.of("token", u.getToken()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req.email() == null || req.password() == null)
            return error(HttpStatus.BAD_REQUEST, "Email and password are required");

        return users.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .<ResponseEntity<?>>map(u -> {
                    u.setToken(UUID.randomUUID().toString());
                    users.save(u);
                    return ResponseEntity.ok(Map.of("token", u.getToken()));
                })
                .orElseGet(() -> error(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String auth) {
        if (auth != null && auth.startsWith("Bearer ")) {
            users.findByToken(auth.substring(7)).ifPresent(u -> {
                u.setToken(null);
                users.save(u);
            });
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private ResponseEntity<?> error(HttpStatus status, String msg) {
        return ResponseEntity.status(status).body(Map.of("error", msg));
    }
}
