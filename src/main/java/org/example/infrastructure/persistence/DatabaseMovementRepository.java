package org.example.infrastructure.persistence;

import org.example.application.ports.out.MovementRepository;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.enums.StockLocation;
import org.example.infrastructure.config.Database;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class DatabaseMovementRepository implements MovementRepository {
    // In-memory storage for demonstration (replace with actual database operations)
    private final List<StockMovementReportItem> movements = new ArrayList<>();

    public DatabaseMovementRepository(Database database) {
        // Database connection can be used when implementing actual database operations
    }

    @Override
    public void recordStockIn(String itemCode, int quantity, StockLocation location, LocalDateTime dateTime, String description) {
        StockMovementReportItem movement = new StockMovementReportItem(
            itemCode,
            "EXTERNAL", // fromLocation
            location.toString(), // toLocation
            quantity, // quantityMoved
            dateTime.toLocalDate().toString() // date
        );
        movements.add(movement);
    }

    @Override
    public void recordMovement(String itemCode, int quantity, String movementType, LocalDate date) {
        StockMovementReportItem movement = new StockMovementReportItem(
            itemCode,
            "UNKNOWN", // fromLocation
            "UNKNOWN", // toLocation
            quantity,
            date.toString()
        );
        movements.add(movement);
    }

    @Override
    public List<StockMovementReportItem> getMovementsBetween(LocalDate startDate, LocalDate endDate) {
        return movements.stream()
                .filter(movement -> {
                    LocalDate movementDate = LocalDate.parse(movement.getDate());
                    return !movementDate.isBefore(startDate) && !movementDate.isAfter(endDate);
                })
                .toList();
    }

    @Override
    public List<StockMovementReportItem> getMovementsByItem(String itemCode) {
        return movements.stream()
                .filter(movement -> itemCode.equals(movement.getItemCode()))
                .toList();
    }

    @Override
    public List<StockMovementReportItem> getAllMovements() {
        return new ArrayList<>(movements);
    }

    @Override
    public List<StockMovementReportItem> getStockMovements(String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);
        return getMovementsBetween(start, end);
    }
}
