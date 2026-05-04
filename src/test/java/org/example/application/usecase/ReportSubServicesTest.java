package org.example.application.usecase.Reports;

import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.BillRepository;
import org.example.application.ports.out.MovementRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Bill;
import org.example.domain.model.BillLine;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Report Sub Service Tests")
class ReportSubServicesTest {

    @Test
    @DisplayName("SalesReportService should return sales data from bill repository")
    void salesReportServiceShouldReturnSalesDataFromBillRepository() {
        FakeBillRepository billRepository = new FakeBillRepository();
        SalesReportService service = new SalesReportService(billRepository);

        List<SalesReportItem> result = service.generateReport("2026-05-01", "2026-05-31");

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(SalesReportItem::getItemCode)
                .containsExactly("APPLE001", "MILK001");

        assertThat(billRepository.salesStartDate).isEqualTo("2026-05-01");
        assertThat(billRepository.salesEndDate).isEqualTo("2026-05-31");
    }

    @Test
    @DisplayName("RevenueReportService should calculate revenue from bills within date range")
    void revenueReportServiceShouldCalculateRevenueFromBillsWithinDateRange() {
        FakeBillRepository billRepository = new FakeBillRepository();
        RevenueReportService service = new RevenueReportService(billRepository);

        List<RevenueReportItem> result = service.generateReport("2026-05-01", "2026-05-31");

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(RevenueReportItem::getItemCode)
                .containsExactlyInAnyOrder("APPLE001", "MILK001");
    }

    @Test
    @DisplayName("StockMovementReportService should return movement data from movement repository")
    void stockMovementReportServiceShouldReturnMovementDataFromMovementRepository() {
        FakeMovementRepository movementRepository = new FakeMovementRepository();
        StockMovementReportService service = new StockMovementReportService(movementRepository);

        List<StockMovementReportItem> result = service.generateReport("2026-05-01", "2026-05-31");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getItemCode()).isEqualTo("APPLE001");
        assertThat(result.get(0).getFromLocation()).isEqualTo("MAIN_STORE");
        assertThat(result.get(0).getToLocation()).isEqualTo("SHELF");

        assertThat(movementRepository.startDate).isEqualTo("2026-05-01");
        assertThat(movementRepository.endDate).isEqualTo("2026-05-31");
    }

    @Test
    @DisplayName("StockByBatchReportService should return batch stock data from batch repository")
    void stockByBatchReportServiceShouldReturnBatchStockDataFromBatchRepository() {
        FakeBatchRepository batchRepository = new FakeBatchRepository();
        StockByBatchReportService service = new StockByBatchReportService(batchRepository);

        List<StockByBatchReportItem> result = service.generateReport();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(StockByBatchReportItem::getItemCode)
                .containsExactly("APPLE001", "MILK001");

        assertThat(batchRepository.stockByBatchCalled).isTrue();
    }

    @Test
    @DisplayName("ReorderReportService should return low stock items using threshold")
    void reorderReportServiceShouldReturnLowStockItemsUsingThreshold() {
        FakeStockRepository stockRepository = new FakeStockRepository();
        ReorderReportService service = new ReorderReportService(stockRepository);

        List<StockItem> result = service.generateReport(50);

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(StockItem::getItemCode)
                .containsExactly("APPLE001", "BREAD001");

        assertThat(stockRepository.lastThreshold).isEqualTo(50);
    }

    @Test
    @DisplayName("ReportUseCaseImpl should combine all report sub services")
    void reportUseCaseImplShouldCombineAllReportSubServices() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeBatchRepository batchRepository = new FakeBatchRepository();
        FakeMovementRepository movementRepository = new FakeMovementRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        ReportUseCaseImpl service = new ReportUseCaseImpl(
                new SalesReportService(billRepository),
                new RevenueReportService(billRepository),
                new StockMovementReportService(movementRepository),
                new StockByBatchReportService(batchRepository),
                new ReorderReportService(stockRepository)
        );

        assertThat(service.getSalesReportData()).hasSize(2);

        assertThat(service.getRevenueReportData())
                .extracting(RevenueReportItem::getItemCode)
                .containsExactlyInAnyOrder("APPLE001", "MILK001", "OLD001");

        assertThat(service.getStockMovementReportData()).hasSize(2);
        assertThat(service.getStockByBatchReportData()).hasSize(2);
        assertThat(service.getReorderReportData()).hasSize(2);

        assertThat(stockRepository.lastThreshold).isEqualTo(50);
    }

    @Test
    @DisplayName("ReportUseCaseImpl should reject null dependencies")
    void reportUseCaseImplShouldRejectNullDependencies() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeBatchRepository batchRepository = new FakeBatchRepository();
        FakeMovementRepository movementRepository = new FakeMovementRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        SalesReportService sales = new SalesReportService(billRepository);
        RevenueReportService revenue = new RevenueReportService(billRepository);
        StockMovementReportService movement = new StockMovementReportService(movementRepository);
        StockByBatchReportService batch = new StockByBatchReportService(batchRepository);
        ReorderReportService reorder = new ReorderReportService(stockRepository);

        assertThatThrownBy(() -> new ReportUseCaseImpl(null, revenue, movement, batch, reorder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("SalesReportService cannot be null");

        assertThatThrownBy(() -> new ReportUseCaseImpl(sales, null, movement, batch, reorder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("RevenueReportService cannot be null");

        assertThatThrownBy(() -> new ReportUseCaseImpl(sales, revenue, null, batch, reorder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("StockMovementReportService cannot be null");

        assertThatThrownBy(() -> new ReportUseCaseImpl(sales, revenue, movement, null, reorder))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("StockByBatchReportService cannot be null");

        assertThatThrownBy(() -> new ReportUseCaseImpl(sales, revenue, movement, batch, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ReorderReportService cannot be null");
    }

    static class FakeBillRepository implements BillRepository {

        String salesStartDate;
        String salesEndDate;

        @Override
        public Bill save(Bill bill) {
            return bill;
        }

        @Override
        public Optional<Bill> findById(Long id) {
            return Optional.empty();
        }

        @Override
        public List<Bill> findByUserId(int userId) {
            return List.of();
        }

        @Override
        public List<Bill> findAll() {
            BillLine appleLine = new BillLine("APPLE001", "Red Apple", 100.0, 2, 10.0);
            BillLine milkLine = new BillLine("MILK001", "Fresh Milk", 250.0, 1, 0.0);

            Bill insideRangeBill = new Bill(
                    1L,
                    101,
                    LocalDate.of(2026, 5, 10),
                    List.of(appleLine, milkLine),
                    430.0
            );

            BillLine oldLine = new BillLine("OLD001", "Old Item", 100.0, 1, 0.0);

            Bill outsideRangeBill = new Bill(
                    2L,
                    102,
                    LocalDate.of(2026, 4, 1),
                    List.of(oldLine),
                    100.0
            );

            return List.of(insideRangeBill, outsideRangeBill);
        }

        @Override
        public void deleteById(Long id) {
        }

        @Override
        public List<SalesReportItem> getSalesData(String startDate, String endDate) {
            this.salesStartDate = startDate;
            this.salesEndDate = endDate;

            return List.of(
                    new SalesReportItem("APPLE001", 5, 500.00),
                    new SalesReportItem("MILK001", 3, 750.00)
            );
        }

        @Override
        public List<RevenueReportItem> getRevenueData(String startDate, String endDate) {
            return List.of(
                    new RevenueReportItem("APPLE001", 500.00),
                    new RevenueReportItem("MILK001", 750.00)
            );
        }
    }

    static class FakeBatchRepository implements BatchRepository {

        boolean stockByBatchCalled = false;

        @Override
        public Batch save(Batch batch) {
            return batch;
        }

        @Override
        public Optional<Batch> findById(Long id) {
            return Optional.empty();
        }

        @Override
        public List<Batch> findByItemCodeOrderByExpiry(String itemCode) {
            return List.of();
        }

        @Override
        public List<Batch> findByItemCode(String itemCode) {
            return List.of();
        }

        @Override
        public List<Batch> findAll() {
            return List.of();
        }

        @Override
        public void deleteById(Long id) {
        }

        @Override
        public void update(Long id, LocalDate purchasedOn, int qtyInitial, int qtyAvailable, LocalDate expiresOn) {
        }

        @Override
        public int decreaseAvailable(Long id, int amount) {
            return 0;
        }

        @Override
        public List<StockByBatchReportItem> getStockByBatch() {
            stockByBatchCalled = true;

            return List.of(
                    new StockByBatchReportItem("APPLE001", "BATCH001", 40),
                    new StockByBatchReportItem("MILK001", "BATCH002", 20)
            );
        }
    }

    static class FakeMovementRepository implements MovementRepository {

        String startDate;
        String endDate;

        @Override
        public void recordStockIn(String itemCode, int quantity, StockLocation location, LocalDateTime dateTime, String description) {
        }

        @Override
        public void recordMovement(String itemCode, int quantity, String movementType, LocalDate date) {
        }

        @Override
        public List<StockMovementReportItem> getMovementsBetween(LocalDate startDate, LocalDate endDate) {
            return List.of();
        }

        @Override
        public List<StockMovementReportItem> getMovementsByItem(String itemCode) {
            return List.of();
        }

        @Override
        public List<StockMovementReportItem> getAllMovements() {
            return List.of();
        }

        @Override
        public List<StockMovementReportItem> getStockMovements(String startDate, String endDate) {
            this.startDate = startDate;
            this.endDate = endDate;

            return List.of(
                    new StockMovementReportItem("APPLE001", "MAIN_STORE", "SHELF", 40, "2026-05-01"),
                    new StockMovementReportItem("MILK001", "MAIN_STORE", "WEBSITE", 20, "2026-05-01")
            );
        }
    }

    static class FakeStockRepository implements StockRepository {

        int lastThreshold = 0;

        @Override
        public void add(String itemCode, StockLocation location, int quantity) {
        }

        @Override
        public int getQty(String itemCode, StockLocation location) {
            return 0;
        }

        @Override
        public void updateStock(String itemCode, StockLocation location, int quantity) {
        }

        @Override
        public int getStockLevel(String itemCode, StockLocation location) {
            return 0;
        }

        @Override
        public List<StockItem> getAllStockLevels() {
            return List.of();
        }

        @Override
        public List<StockItem> getStockByLocation(StockLocation location) {
            return List.of();
        }

        @Override
        public List<StockItem> getLowStockItems() {
            return List.of();
        }

        @Override
        public List<StockItem> getStockBelowThreshold(int threshold) {
            this.lastThreshold = threshold;

            return List.of(
                    new StockItem("APPLE001", "Red Apple", 5, 2, 10),
                    new StockItem("BREAD001", "White Bread", 3, 1, 8)
            );
        }
    }
}