package org.example.application.usecase.Reports;

import org.example.application.ports.in.ReportUseCase;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;

import java.util.List;

public class ReportUseCaseImpl implements ReportUseCase {

    private static final String DEFAULT_START_DATE = "1900-01-01";
    private static final String DEFAULT_END_DATE = "2999-12-31";
    private static final int DEFAULT_REORDER_THRESHOLD = 50;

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

        if (salesReportService == null) {
            throw new IllegalArgumentException("SalesReportService cannot be null");
        }
        if (revenueReportService == null) {
            throw new IllegalArgumentException("RevenueReportService cannot be null");
        }
        if (stockMovementReportService == null) {
            throw new IllegalArgumentException("StockMovementReportService cannot be null");
        }
        if (stockByBatchReportService == null) {
            throw new IllegalArgumentException("StockByBatchReportService cannot be null");
        }
        if (reorderReportService == null) {
            throw new IllegalArgumentException("ReorderReportService cannot be null");
        }

        this.salesReportService = salesReportService;
        this.revenueReportService = revenueReportService;
        this.stockMovementReportService = stockMovementReportService;
        this.stockByBatchReportService = stockByBatchReportService;
        this.reorderReportService = reorderReportService;
    }

    @Override
    public List<SalesReportItem> getSalesReportData() {
        return salesReportService.generateReport(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<RevenueReportItem> getRevenueReportData() {
        return revenueReportService.generateReport(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<StockMovementReportItem> getStockMovementReportData() {
        return stockMovementReportService.generateReport(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<StockByBatchReportItem> getStockByBatchReportData() {
        return stockByBatchReportService.generateReport();
    }

    @Override
    public List<StockItem> getReorderReportData() {
        return reorderReportService.generateReport(DEFAULT_REORDER_THRESHOLD);
    }
}