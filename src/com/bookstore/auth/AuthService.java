package com.bookstore.auth;

import com.bookstore.exception.AuthenticationException;
import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {
    private final UserRepository userRepository;
    private User loggedInUser = null;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public User login(String email, String password) {
        try {
            User user = userRepository.findByEmail(email);
            if (!user.isActive())
                throw new AuthenticationException("Account is deactivated.");
            if (!user.getPasswordHash().equals(hashPassword(password)))
                throw new AuthenticationException("Invalid password.");
            loggedInUser = user;
            System.out.println("Login successful! Welcome, " + user.getName());
            return user;
        } catch (com.bookstore.exception.UserNotFoundException e) {
            throw new AuthenticationException("No account found with email: " + email);
        }
    }

    public void logout() {
        if (loggedInUser != null) {
            System.out.println("Goodbye, " + loggedInUser.getName() + "!");
            loggedInUser = null;
        }
    }

    public User    getCurrentUser() { return loggedInUser; }
    public boolean isLoggedIn()     { return loggedInUser != null; }

    public void requireAdmin() {
        if (!isLoggedIn() || !loggedInUser.isAdmin())
            throw new AuthenticationException("Admin access required.");
    }

    public void requireLogin() {
        if (!isLoggedIn())
            throw new AuthenticationException("Please log in first.");
    }
}