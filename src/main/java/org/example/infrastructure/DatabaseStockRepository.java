package org.example.infrastructure;

import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Reports.StockItem;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.util.*;

public class DatabaseStockRepository implements StockRepository {

    private final Database database;

    public DatabaseStockRepository(Database database) {
        this.database = database;
    }

    @Override
    public void add(String itemCode, StockLocation location, int quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be positive");
        }

        String table = tableFor(location);

        String updateSql = "UPDATE " + table + " SET quantity = quantity + ? WHERE item_code = ?";
        String insertSql = "INSERT INTO " + table + " (item_code, quantity) VALUES (?, ?)";

        try (Connection c = database.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setInt(1, quantity);
                ps.setString(2, itemCode);
                int updated = ps.executeUpdate();

                if (updated == 0) {
                    try (PreparedStatement insert = c.prepareStatement(insertSql)) {
                        insert.setString(1, itemCode);
                        insert.setInt(2, quantity);
                        insert.executeUpdate();
                    }
                }
            }

            syncAggregateStock(c, itemCode);

        } catch (SQLException e) {
            throw new RuntimeException("Database error in StockRepository.add: " + e.getMessage(), e);
        }
    }

    @Override
    public int getQty(String itemCode, StockLocation location) {
        String table = tableFor(location);
        return getQtyFromTable(table, itemCode);
    }

    @Override
    public void updateStock(String itemCode, StockLocation location, int quantity) {
        if (quantity < 0) {
            throw new RuntimeException("Stock quantity cannot be negative");
        }

        String table = tableFor(location);

        String updateSql = "UPDATE " + table + " SET quantity = ? WHERE item_code = ?";
        String insertSql = "INSERT INTO " + table + " (item_code, quantity) VALUES (?, ?)";

        try (Connection c = database.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setInt(1, quantity);
                ps.setString(2, itemCode);
                int updated = ps.executeUpdate();

                if (updated == 0) {
                    try (PreparedStatement insert = c.prepareStatement(insertSql)) {
                        insert.setString(1, itemCode);
                        insert.setInt(2, quantity);
                        insert.executeUpdate();
                    }
                }
            }

            syncAggregateStock(c, itemCode);

        } catch (SQLException e) {
            throw new RuntimeException("Database error in StockRepository.updateStock: " + e.getMessage(), e);
        }
    }

    @Override
    public int getStockLevel(String itemCode, StockLocation location) {
        return getQty(itemCode, location);
    }

    @Override
    public List<StockItem> getAllStockLevels() {
        Set<String> itemCodes = new TreeSet<>();
        itemCodes.addAll(getItemCodesFromTable("main_store"));
        itemCodes.addAll(getItemCodesFromTable("shelf_stock"));
        itemCodes.addAll(getItemCodesFromTable("online_stock"));

        List<StockItem> result = new ArrayList<>();

        for (String itemCode : itemCodes) {
            result.add(new StockItem(
                    itemCode,
                    getItemName(itemCode),
                    getQty(itemCode, StockLocation.SHELF),
                    getQty(itemCode, StockLocation.MAIN_STORE),
                    getQty(itemCode, StockLocation.WEBSITE)
            ));
        }

        return result;
    }

    @Override
    public List<StockItem> getStockByLocation(StockLocation location) {
        String table = tableFor(location);
        Set<String> itemCodes = getItemCodesFromTable(table);

        List<StockItem> result = new ArrayList<>();

        for (String itemCode : itemCodes) {
            int qty = getQty(itemCode, location);

            int shelf = location == StockLocation.SHELF ? qty : 0;
            int main = location == StockLocation.MAIN_STORE ? qty : 0;
            int website = location == StockLocation.WEBSITE ? qty : 0;

            result.add(new StockItem(itemCode, getItemName(itemCode), shelf, main, website));
        }

        return result;
    }

    @Override
    public List<StockItem> getLowStockItems() {
        return getStockBelowThreshold(10);
    }

    @Override
    public List<StockItem> getStockBelowThreshold(int threshold) {
        return getAllStockLevels().stream()
                .filter(item -> item.getQtyShelf() + item.getQtyStore() + item.getQtyMain() < threshold)
                .toList();
    }

    private String tableFor(StockLocation location) {
        if (location == StockLocation.MAIN_STORE) {
            return "main_store";
        }

        if (location == StockLocation.SHELF) {
            return "shelf_stock";
        }

        if (location == StockLocation.WEBSITE) {
            return "online_stock";
        }

        throw new RuntimeException("Unsupported stock location: " + location);
    }

    private int getQtyFromTable(String table, String itemCode) {
        String sql = "SELECT quantity FROM " + table + " WHERE item_code = ?";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error reading stock from " + table + ": " + e.getMessage(), e);
        }

        return 0;
    }

    private Set<String> getItemCodesFromTable(String table) {
        Set<String> codes = new TreeSet<>();
        String sql = "SELECT item_code FROM " + table;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                codes.add(rs.getString("item_code"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error reading item codes from " + table + ": " + e.getMessage(), e);
        }

        return codes;
    }

    private String getItemName(String itemCode) {
        String sql = "SELECT name FROM items WHERE item_code = ?";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }

        } catch (SQLException ignored) {
            // If item name cannot be found, use item code.
        }

        return itemCode;
    }

    private void syncAggregateStock(Connection c, String itemCode) throws SQLException {
        int total =
                getQtyFromTable("main_store", itemCode) +
                        getQtyFromTable("shelf_stock", itemCode) +
                        getQtyFromTable("online_stock", itemCode);

        String updateSql = "UPDATE stock SET quantity = ? WHERE item_code = ?";
        String insertSql = "INSERT INTO stock (item_code, quantity) VALUES (?, ?)";

        try (PreparedStatement ps = c.prepareStatement(updateSql)) {
            ps.setInt(1, total);
            ps.setString(2, itemCode);

            int updated = ps.executeUpdate();

            if (updated == 0) {
                try (PreparedStatement insert = c.prepareStatement(insertSql)) {
                    insert.setString(1, itemCode);
                    insert.setInt(2, total);
                    insert.executeUpdate();
                }
            }
        }
    }
}