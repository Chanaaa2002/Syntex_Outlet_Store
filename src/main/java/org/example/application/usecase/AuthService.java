package org.example.application.usecase;

import org.example.application.ports.in.AuthUseCase;
import org.example.application.ports.out.UserRepository;
import org.example.domain.model.User;

public class AuthService implements AuthUseCase {
    private final UserRepository userRepo;

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public User login(String username, String password) {
        return userRepo.findByUsername(username)
                .filter(u -> isOk(u.getPassword(), password))  // Validate password
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));
    }

    private boolean isOk(String stored, String given) {
        // Demo: Allow null/empty passwords to be accepted (or empty password input)
        if (stored == null || stored.isBlank()) return true;
        return stored.equals(given);  // Later, you can hash and compare
    }

    @Override
    public User register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("Username cannot be empty");
        }

        if (userRepo.existsByUsername(username)) {
            throw new RuntimeException("Username already exists: " + username);
        }

        return userRepo.createCustomer(username, password);
    }
}
