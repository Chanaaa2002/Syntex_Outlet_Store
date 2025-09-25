package org.example.application.usecase.Reports;

import org.example.application.ports.in.ReportUseCase;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;

import java.util.List;

public class ReportUseCaseImpl implements ReportUseCase {

    private final SalesReportService salesReportService;
    private final RevenueReportService revenueReportService;
    private final StockMovementReportService stockMovementReportService;
    private final StockByBatchReportService stockByBatchReportService;
    private final ReorderReportService reorderReportService;

    public ReportUseCaseImpl(SalesReportService salesReportService,
                             RevenueReportService revenueReportService,
                             StockMovementReportService stockMovementReportService,
                             StockByBatchReportService stockByBatchReportService,
                             ReorderReportService reorderReportService) {
        this.salesReportService = salesReportService;
        this.revenueReportService = revenueReportService;
        this.stockMovementReportService = stockMovementReportService;
        this.stockByBatchReportService = stockByBatchReportService;
        this.reorderReportService = reorderReportService;
    }

    @Override
    public List<SalesReportItem> getSalesReportData() {
        String threshold = "50";
        return salesReportService.generateReport(threshold, "");  // Passing the String threshold
    }

    @Override
    public List<RevenueReportItem> getRevenueReportData() {
        String threshold = "50";  // Example threshold as String
        return revenueReportService.generateReport(threshold, "");  // Passing the String threshold
    }

    @Override
    public List<StockMovementReportItem> getStockMovementReportData() {
        String threshold = "50";  // Example threshold as String
        return stockMovementReportService.generateReport(threshold, "");  // Passing the String threshold
    }

    @Override
    public List<StockByBatchReportItem> getStockByBatchReportData() {
        return stockByBatchReportService.generateReport();
    }

    @Override
    public List<StockItem> getReorderReportData() {
        int threshold = 50;
        return reorderReportService.generateReport(threshold);
    }
}
