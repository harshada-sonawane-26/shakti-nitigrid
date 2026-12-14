package com.shakti.nitigrid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository users;

    public AdminController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers(@RequestHeader(value = "Authorization", required = false) String auth) {
        Optional<User> me = admin(auth);
        if (me.isEmpty()) return forbidden();

        List<Map<String, Object>> rows = users.findAll().stream()
                .map(u -> Map.<String, Object>of(
                        "id", u.getId(),
                        "name", u.getName(),
                        "email", u.getEmail(),
                        "coins", u.getCoins(),
                        "role", u.getRole()))
                .toList();
        return ResponseEntity.ok(rows);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@RequestHeader(value = "Authorization", required = false) String auth,
                                        @PathVariable Long id) {
        Optional<User> me = admin(auth);
        if (me.isEmpty()) return forbidden();
        if (me.get().getId().equals(id))
            return ResponseEntity.badRequest().body(Map.of("error", "You cannot delete your own admin account"));

        users.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private Optional<User> admin(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) return Optional.empty();
        return users.findByToken(auth.substring(7)).filter(User::isAdmin);
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Admin only"));
    }
}
