package org.example.application.usecase;

import org.example.application.ports.in.ReportUseCase;
import org.example.application.ports.out.BillRepository;
import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.ItemRepository;
import org.example.application.ports.out.MovementRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.model.Reports.StockItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReportService implements ReportUseCase {

    private static final String DEFAULT_START_DATE = "1900-01-01";
    private static final String DEFAULT_END_DATE = "2999-12-31";
    private static final int DEFAULT_REORDER_THRESHOLD = 50;

    private final BillRepository billRepository;
    private final BatchRepository batchRepository;
    private final ItemRepository itemRepository;
    private final MovementRepository movementRepository;
    private final StockRepository stockRepository;

    public ReportService(BillRepository billRepository,
                         BatchRepository batchRepository,
                         ItemRepository itemRepository,
                         MovementRepository movementRepository,
                         StockRepository stockRepository) {
        this.billRepository = Objects.requireNonNull(billRepository, "BillRepository cannot be null");
        this.batchRepository = Objects.requireNonNull(batchRepository, "BatchRepository cannot be null");
        this.itemRepository = Objects.requireNonNull(itemRepository, "ItemRepository cannot be null");
        this.movementRepository = Objects.requireNonNull(movementRepository, "MovementRepository cannot be null");
        this.stockRepository = Objects.requireNonNull(stockRepository, "StockRepository cannot be null");
    }

    @Override
    public List<SalesReportItem> getSalesReportData() {
        return billRepository.getSalesData(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<RevenueReportItem> getRevenueReportData() {
        return billRepository.getRevenueData(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<StockMovementReportItem> getStockMovementReportData() {
        return movementRepository.getStockMovements(DEFAULT_START_DATE, DEFAULT_END_DATE);
    }

    @Override
    public List<StockByBatchReportItem> getStockByBatchReportData() {
        return batchRepository.getStockByBatch();
    }

    @Override
    public List<StockItem> getReorderReportData() {
        return stockRepository.getStockBelowThreshold(DEFAULT_REORDER_THRESHOLD);
    }

    public String getReportPeriodLabel() {
        return LocalDate.now().toString();
    }
}