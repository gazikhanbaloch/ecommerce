package com.bookstore.service;

import com.bookstore.auth.AuthService;
import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import java.util.List;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;
    private final AuthService    authService;

    public UserService(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService    = authService;
    }

    private String generateId() {
        return "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public User register(String name, String email, String password) {
        if (userRepository.existsByEmail(email))
            throw new IllegalArgumentException("Email already registered: " + email);
        if (password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        User user = new User(generateId(), name, email,
                AuthService.hashPassword(password), User.Role.CUSTOMER);
        userRepository.save(user);
        System.out.println("Registered successfully: " + user);
        return user;
    }

    public User createAdmin(String name, String email, String password) {
        authService.requireAdmin();
        User user = new User(generateId(), name, email,
                AuthService.hashPassword(password), User.Role.ADMIN);
        userRepository.save(user);
        System.out.println("Admin created: " + user);
        return user;
    }

    public void deactivateUser(String userId) {
        authService.requireAdmin();
        User user = userRepository.findById(userId);
        user.setActive(false);
        System.out.println("User deactivated: " + user.getName());
    }

    public List<User> getAllUsers() {
        authService.requireAdmin();
        return userRepository.findAll();
    }

    public User getProfile(String userId) {
        authService.requireLogin();
        return userRepository.findById(userId);
    }

    public void printUserReport() {
        authService.requireAdmin();
        List<User> all = userRepository.findAll();
        System.out.println("\n========== USER REPORT ==========");
        System.out.printf("Total users: %d%n", all.size());
        long admins = all.stream().filter(User::isAdmin).count();
        System.out.printf("Admins: %d | Customers: %d%n", admins, all.size() - admins);
        all.forEach(System.out::println);
        System.out.println("=================================\n");
    }
}