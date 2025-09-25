package org.example.domain.model;

import org.example.domain.enums.Role;

public class User {
    private final int id;
    private final String username;
    private final String password;  // Password can be null or empty (for demo purposes)
    private final Role role;        // User's role (MANAGER, STOCK, CASHIER)

    public User(int id, String username, String password, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}
