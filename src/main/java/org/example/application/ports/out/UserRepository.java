package org.example.application.ports.out;

import org.example.domain.model.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
    User createCustomer(String username, String password);// Retrieve user by username
}
