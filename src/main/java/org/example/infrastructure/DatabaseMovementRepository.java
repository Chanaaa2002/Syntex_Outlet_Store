package org.example.infrastructure;

import org.example.application.ports.out.MovementRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseMovementRepository implements MovementRepository {

    private final Database database;

    public DatabaseMovementRepository(Database database) {
        this.database = database;
    }

    @Override
    public void recordStockIn(String itemCode, int quantity, StockLocation location, LocalDateTime dateTime, String description) {
        String sql = """
                INSERT INTO stock_movements
                (item_code, from_location, to_location, qty, reason, moved_at, performed_by)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, itemCode);
            ps.setString(2, "MAIN_STORE");
            ps.setString(3, location.name());
            ps.setInt(4, quantity);
            ps.setString(5, description);
            ps.setTimestamp(6, Timestamp.valueOf(dateTime));
            ps.setNull(7, Types.INTEGER);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Database error in MovementRepository.recordStockIn: " + e.getMessage(), e);
        }
    }

    @Override
    public void recordMovement(String itemCode, int quantity, String movementType, LocalDate date) {
        String sql = """
                INSERT INTO stock_movements
                (item_code, from_location, to_location, qty, reason, moved_at, performed_by)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, itemCode);
            ps.setString(2, "UNKNOWN");
            ps.setString(3, "UNKNOWN");
            ps.setInt(4, quantity);
            ps.setString(5, movementType);
            ps.setTimestamp(6, Timestamp.valueOf(date.atStartOfDay()));
            ps.setNull(7, Types.INTEGER);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Database error in MovementRepository.recordMovement: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StockMovementReportItem> getMovementsBetween(LocalDate startDate, LocalDate endDate) {
        String sql = """
                SELECT item_code, from_location, to_location, qty, moved_at
                FROM stock_movements
                WHERE DATE(moved_at) BETWEEN ? AND ?
                ORDER BY moved_at
                """;

        List<StockMovementReportItem> result = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in MovementRepository.getMovementsBetween: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public List<StockMovementReportItem> getMovementsByItem(String itemCode) {
        String sql = """
                SELECT item_code, from_location, to_location, qty, moved_at
                FROM stock_movements
                WHERE item_code = ?
                ORDER BY moved_at
                """;

        List<StockMovementReportItem> result = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in MovementRepository.getMovementsByItem: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public List<StockMovementReportItem> getAllMovements() {
        String sql = """
                SELECT item_code, from_location, to_location, qty, moved_at
                FROM stock_movements
                ORDER BY moved_at
                """;

        List<StockMovementReportItem> result = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in MovementRepository.getAllMovements: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public List<StockMovementReportItem> getStockMovements(String startDate, String endDate) {
        return getMovementsBetween(LocalDate.parse(startDate), LocalDate.parse(endDate));
    }

    private StockMovementReportItem mapRow(ResultSet rs) throws SQLException {
        Timestamp movedAt = rs.getTimestamp("moved_at");

        String date = movedAt == null
                ? ""
                : movedAt.toLocalDateTime().toLocalDate().toString();

        return new StockMovementReportItem(
                rs.getString("item_code"),
                rs.getString("from_location"),
                rs.getString("to_location"),
                rs.getInt("qty"),
                date
        );
    }
}