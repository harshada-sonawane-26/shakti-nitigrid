package com.shakti.nitigrid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final int EARN_AMOUNT = 10;

    private final UserRepository users;

    public ApiController(UserRepository users) {
        this.users = users;
    }

    /** Dashboard numbers. Demo values for now; replace with real meter data later. */
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
                "consumptionMWh", 3.2,
                "energySavedPercent", 12,
                "households", 10000 + users.count(),
                "co2ReducedKg", 5200
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String auth) {
        return currentUser(auth)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(profile(u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in")));
    }

    @PostMapping("/coins/earn")
    public ResponseEntity<?> earn(@RequestHeader(value = "Authorization", required = false) String auth) {
        return currentUser(auth)
                .<ResponseEntity<?>>map(u -> {
                    u.setCoins(u.getCoins() + EARN_AMOUNT);
                    users.save(u);
                    return ResponseEntity.ok(profile(u));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in")));
    }

    private Map<String, Object> profile(User u) {
        long rank = users.countByCoinsGreaterThan(u.getCoins()) + 1;
        return Map.of("name", u.getName(), "email", u.getEmail(), "coins", u.getCoins(), "rank", rank,
                "role", u.getRole());
    }

    private Optional<User> currentUser(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) return Optional.empty();
        return users.findByToken(auth.substring(7));
    }
}
