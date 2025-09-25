package org.example.application.usecase.Reports;

import org.example.application.ports.out.MovementRepository;
import org.example.domain.model.Reports.StockMovementReportItem;
import java.time.LocalDate;
import java.util.List;

public class StockMovementReportService {
    private final MovementRepository movementRepo;

    public StockMovementReportService(MovementRepository movementRepo) {
        this.movementRepo = movementRepo;
    }

    public List<StockMovementReportItem> generateReport(String startDate, String endDate) {
        return movementRepo.getStockMovements(startDate, endDate);
    }
}
