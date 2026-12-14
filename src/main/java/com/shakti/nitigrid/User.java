package com.shakti.nitigrid;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private int coins = 0;

    /** "USER" or "ADMIN". Old rows created before this column existed have null, treated as USER. */
    private String role = "USER";

    @Column(unique = true)
    private String token;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }
    public String getRole() { return role == null ? "USER" : role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
