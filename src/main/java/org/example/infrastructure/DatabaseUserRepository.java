package org.example.infrastructure;

import org.example.application.ports.out.UserRepository;
import org.example.domain.enums.Role;
import org.example.domain.model.User;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.util.Optional;

public class DatabaseUserRepository implements UserRepository {
    private final Database database;

    public DatabaseUserRepository(Database database) {
        this.database = database;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ? LIMIT 1";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = readUserId(rs);
                    String un = rs.getString("username");
                    String pw = rs.getString("password");
                    Role role = Role.valueOf(rs.getString("role"));

                    return Optional.of(new User(id, un, pw, role));
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error in findByUsername: " + e.getMessage());
            return Optional.empty();
        }

        return Optional.empty();
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error in existsByUsername: " + e.getMessage());
            return false;
        }

        return false;
    }

    @Override
    public User createCustomer(String username, String password) {
        if (existsByUsername(username)) {
            throw new RuntimeException("Username already exists: " + username);
        }

        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, Role.CUSTOMER.name());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new RuntimeException("Creating customer failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);
                    return new User(userId, username, password, Role.CUSTOMER);
                }
            }

            throw new RuntimeException("Creating customer failed, no ID obtained.");

        } catch (SQLException e) {
            throw new RuntimeException("Database error in createCustomer: " + e.getMessage(), e);
        }
    }

    private int readUserId(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();

        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String columnName = metaData.getColumnName(i);

            if ("user_id".equalsIgnoreCase(columnName)) {
                return rs.getInt("user_id");
            }

            if ("id".equalsIgnoreCase(columnName)) {
                return rs.getInt("id");
            }
        }

        throw new SQLException("No user ID column found. Expected 'user_id' or 'id'.");
    }
}