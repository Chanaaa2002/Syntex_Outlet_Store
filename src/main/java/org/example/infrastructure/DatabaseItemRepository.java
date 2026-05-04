package org.example.infrastructure;

import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Item;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class DatabaseItemRepository implements ItemRepository {

    private final Database database;

    public DatabaseItemRepository(Database database) {
        this.database = database;
    }

    @Override
    public Item save(Item item) {
        String itemCode = item.getCode() == null ? null : item.getCode().toUpperCase(Locale.ROOT);

        if (itemCode == null || itemCode.isBlank()) {
            throw new RuntimeException("Item code cannot be empty");
        }

        if (existsByCode(itemCode)) {
            String updateSql = """
                    UPDATE items
                    SET name = ?, unit_price = ?, restock_level = ?
                    WHERE item_code = ?
                    """;

            try (Connection c = database.getConnection();
                 PreparedStatement ps = c.prepareStatement(updateSql)) {

                ps.setString(1, item.getName());
                ps.setDouble(2, item.getPrice());
                ps.setInt(3, item.getRestockLevel());
                ps.setString(4, itemCode);

                ps.executeUpdate();

                return new Item(itemCode, item.getName(), item.getPrice(), item.getRestockLevel());

            } catch (SQLException e) {
                throw new RuntimeException("Database error in ItemRepository.save update: " + e.getMessage(), e);
            }
        }

        String insertSql = """
                INSERT INTO items (item_code, name, unit_price, restock_level)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(insertSql)) {

            ps.setString(1, itemCode);
            ps.setString(2, item.getName());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getRestockLevel());

            ps.executeUpdate();

            return new Item(itemCode, item.getName(), item.getPrice(), item.getRestockLevel());

        } catch (SQLException e) {
            throw new RuntimeException("Database error in ItemRepository.save insert: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Item> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }

        String sql = """
                SELECT item_code, name, unit_price, restock_level
                FROM items
                WHERE item_code = ?
                LIMIT 1
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, code.toUpperCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToItem(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in ItemRepository.findByCode: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Item> findAll() {
        String sql = """
                SELECT item_code, name, unit_price, restock_level
                FROM items
                ORDER BY item_code
                """;

        List<Item> items = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(mapRowToItem(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in ItemRepository.findAll: " + e.getMessage(), e);
        }

        return items;
    }

    @Override
    public void deleteByCode(String code) {
        if (code == null || code.isBlank()) {
            return;
        }

        String sql = """
                DELETE FROM items
                WHERE item_code = ?
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, code.toUpperCase(Locale.ROOT));
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Database error in ItemRepository.deleteByCode: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByCode(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }

        String sql = """
                SELECT COUNT(*)
                FROM items
                WHERE item_code = ?
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, code.toUpperCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in ItemRepository.existsByCode: " + e.getMessage(), e);
        }
    }

    private Item mapRowToItem(ResultSet rs) throws SQLException {
        return new Item(
                rs.getString("item_code"),
                rs.getString("name"),
                rs.getDouble("unit_price"),
                rs.getInt("restock_level")
        );
    }
}