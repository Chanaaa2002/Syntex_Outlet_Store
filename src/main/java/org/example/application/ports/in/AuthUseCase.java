package org.example.application.ports.in;

import org.example.domain.model.User;

public interface AuthUseCase {
    User login(String username, String password);  // Password may be empty
    User register(String username, String password);
}