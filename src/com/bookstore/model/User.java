package com.bookstore.model;

public class User {
    public enum Role { ADMIN, CUSTOMER }

    private String userId;
    private String name;
    private String email;
    private String passwordHash;
    private Role   role;
    private boolean active;

    public User(String userId, String name, String email,
                String passwordHash, Role role) {
        this.userId       = userId;
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.active       = true;
    }

    public String  getUserId()       { return userId; }
    public String  getName()         { return name; }
    public String  getEmail()        { return email; }
    public String  getPasswordHash() { return passwordHash; }
    public Role    getRole()         { return role; }
    public boolean isActive()        { return active; }

    public void setActive(boolean active) { this.active = active; }
    public void setName(String name)      { this.name = name; }

    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() {
        return String.format("[%s] %s <%s> | Role: %s | Active: %b",
                userId, name, email, role, active);
    }
}