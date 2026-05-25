package com.stocktrading.model;

import java.time.LocalDateTime;

/**
 * Represents a platform user.
 * Encapsulates all user-related state and behaviour.
 */
public class User {

    // ── Roles ────────────────────────────────────────────────────────────────
    public enum Role { USER, ADMIN }

    // ── Fields ───────────────────────────────────────────────────────────────
    private int           id;
    private String        username;
    private String        email;
    private String        passwordHash;
    private String        fullName;
    private Role          role;
    private double        balance;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private boolean       active;

    // ── Constructors ─────────────────────────────────────────────────────────

    public User() {}

    public User(int id, String username, String email, String fullName,
                Role role, double balance) {
        this.id       = id;
        this.username = username;
        this.email    = email;
        this.fullName = fullName;
        this.role     = role;
        this.balance  = balance;
        this.active   = true;
    }

    // ── Business methods ─────────────────────────────────────────────────────

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean hasSufficientBalance(double amount) {
        return balance >= amount;
    }

    public void debit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Debit amount must be positive.");
        if (!hasSufficientBalance(amount))
            throw new IllegalStateException("Insufficient balance.");
        this.balance -= amount;
    }

    public void credit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Credit amount must be positive.");
        this.balance += amount;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getUsername()                 { return username; }
    public void setUsername(String username)    { this.username = username; }

    public String getEmail()                    { return email; }
    public void setEmail(String email)          { this.email = email; }

    public String getPasswordHash()             { return passwordHash; }
    public void setPasswordHash(String hash)    { this.passwordHash = hash; }

    public String getFullName()                 { return fullName; }
    public void setFullName(String fullName)    { this.fullName = fullName; }

    public Role getRole()                       { return role; }
    public void setRole(Role role)              { this.role = role; }

    public double getBalance()                  { return balance; }
    public void setBalance(double balance)      { this.balance = balance; }

    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)     { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin()                   { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin)     { this.lastLogin = lastLogin; }

    public boolean isActive()                  { return active; }
    public void setActive(boolean active)      { this.active = active; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role=" + role + '}';
    }
}
