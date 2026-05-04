package org.example.infrastructure;

import org.example.application.ports.out.DiscountRepository;
import org.example.infrastructure.config.Database;

import java.sql.*;

public class DatabaseDiscountRepository implements DiscountRepository {

    private final Database database;

    public DatabaseDiscountRepository(Database database) {
        this.database = database;
    }

    @Override
    public Double getBatchDiscount(Long batchId) {
        String sql = """
                SELECT discount_pct
                FROM batch_discounts
                WHERE batch_id = ?
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, batchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("discount_pct");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error while reading batch discount: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public void setBatchDiscount(Long batchId, Double discountPercentage) {
        if (batchId == null) {
            throw new RuntimeException("Batch id cannot be null");
        }

        if (discountPercentage == null || discountPercentage < 0 || discountPercentage > 100) {
            throw new RuntimeException("Discount percentage must be between 0 and 100");
        }

        try (Connection c = database.getConnection()) {
            c.setAutoCommit(false);

            try {
                String itemCode = findItemCodeByBatchId(c, batchId);

                if (itemCode == null) {
                    throw new RuntimeException("Batch not found. Please enter a valid batch ID from the batch list.");
                }

                saveBatchDiscount(c, batchId, discountPercentage);
                saveItemDiscountMirror(c, itemCode, discountPercentage);

                c.commit();

            } catch (SQLException e) {
                c.rollback();
                throw new RuntimeException("Database error while saving discount: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database connection error while saving discount: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeBatchDiscount(Long batchId) {
        try (Connection c = database.getConnection()) {
            c.setAutoCommit(false);

            try {
                String itemCode = findItemCodeByBatchId(c, batchId);

                String deleteBatchSql = """
                        DELETE FROM batch_discounts
                        WHERE batch_id = ?
                        """;

                try (PreparedStatement ps = c.prepareStatement(deleteBatchSql)) {
                    ps.setLong(1, batchId);
                    ps.executeUpdate();
                }

                if (itemCode != null) {
                    String deactivateSql = """
                            UPDATE discounts
                            SET active = 0, end_date = CURDATE()
                            WHERE item_code = ? AND active = 1
                            """;

                    try (PreparedStatement ps = c.prepareStatement(deactivateSql)) {
                        ps.setString(1, itemCode);
                        ps.executeUpdate();
                    }
                }

                c.commit();

            } catch (SQLException e) {
                c.rollback();
                throw new RuntimeException("Database error while removing discount: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database connection error while removing discount: " + e.getMessage(), e);
        }
    }

    private String findItemCodeByBatchId(Connection c, Long batchId) throws SQLException {
        String sql = """
                SELECT item_code
                FROM batches
                WHERE id = ?
                """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, batchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("item_code");
                }
            }
        }

        return null;
    }

    private void saveBatchDiscount(Connection c, Long batchId, Double discountPercentage) throws SQLException {
        String sql = """
                INSERT INTO batch_discounts (batch_id, discount_pct)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE discount_pct = VALUES(discount_pct)
                """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, batchId);
            ps.setDouble(2, discountPercentage);
            ps.executeUpdate();
        }
    }

    private void saveItemDiscountMirror(Connection c, String itemCode, Double discountPercentage) throws SQLException {
        String deactivateOldSql = """
                UPDATE discounts
                SET active = 0, end_date = CURDATE()
                WHERE item_code = ? AND active = 1
                """;

        try (PreparedStatement ps = c.prepareStatement(deactivateOldSql)) {
            ps.setString(1, itemCode);
            ps.executeUpdate();
        }

        String insertSql = """
                INSERT INTO discounts (item_code, discount_pct, start_date, end_date, active)
                VALUES (?, ?, CURDATE(), NULL, 1)
                """;

        try (PreparedStatement ps = c.prepareStatement(insertSql)) {
            ps.setString(1, itemCode);
            ps.setDouble(2, discountPercentage);
            ps.executeUpdate();
        }
    }
}