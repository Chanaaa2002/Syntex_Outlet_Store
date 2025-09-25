package org.example.application.ports.out;

import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.enums.StockLocation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MovementRepository {
    // Methods used by MoveStockService
    void recordStockIn(String itemCode, int quantity, StockLocation location, LocalDateTime dateTime, String description);

    // Methods used by ReportService and StockMovementReportService
    void recordMovement(String itemCode, int quantity, String movementType, LocalDate date);
    List<StockMovementReportItem> getMovementsBetween(LocalDate startDate, LocalDate endDate);
    List<StockMovementReportItem> getMovementsByItem(String itemCode);
    List<StockMovementReportItem> getAllMovements();
    List<StockMovementReportItem> getStockMovements(String startDate, String endDate);
}
