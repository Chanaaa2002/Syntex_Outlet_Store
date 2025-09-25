package org.example.application.usecase.Reports;

import org.example.application.ports.out.StockRepository;
import org.example.domain.model.Reports.StockItem   ;

import java.util.List;

public class ReorderReportService {
    private final StockRepository stockRepo;

    public ReorderReportService(StockRepository stockRepo) {
        this.stockRepo = stockRepo;
    }

    public List<StockItem> generateReport(int threshold) {
        return stockRepo.getStockBelowThreshold(threshold);
    }
}
