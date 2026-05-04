package org.example.application.usecase;

import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.BillRepository;
import org.example.application.ports.out.ItemRepository;
import org.example.application.ports.out.MovementRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Bill;
import org.example.domain.model.Item;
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

@DisplayName("ReportService Tests")
class ReportServiceTest {

    @Test
    @DisplayName("Should return sales report data from bill repository")
    void shouldReturnSalesReportDataFromBillRepository() {
        FakeBillRepository billRepository = new FakeBillRepository();

        ReportService service = new ReportService(
                billRepository,
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        );

        List<SalesReportItem> result = service.getSalesReportData();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(SalesReportItem::getItemCode)
                .containsExactly("APPLE001", "MILK001");

        assertThat(billRepository.salesReportCalled).isTrue();
    }

    @Test
    @DisplayName("Should return revenue report data from bill repository")
    void shouldReturnRevenueReportDataFromBillRepository() {
        FakeBillRepository billRepository = new FakeBillRepository();

        ReportService service = new ReportService(
                billRepository,
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        );

        List<RevenueReportItem> result = service.getRevenueReportData();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(RevenueReportItem::getItemCode)
                .containsExactly("APPLE001", "MILK001");

        assertThat(billRepository.revenueReportCalled).isTrue();
    }

    @Test
    @DisplayName("Should return stock movement report data from movement repository")
    void shouldReturnStockMovementReportDataFromMovementRepository() {
        FakeMovementRepository movementRepository = new FakeMovementRepository();

        ReportService service = new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                new FakeItemRepository(),
                movementRepository,
                new FakeStockRepository()
        );

        List<StockMovementReportItem> result = service.getStockMovementReportData();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getItemCode()).isEqualTo("APPLE001");
        assertThat(result.get(0).getFromLocation()).isEqualTo("MAIN_STORE");
        assertThat(result.get(0).getToLocation()).isEqualTo("SHELF");

        assertThat(movementRepository.stockMovementReportCalled).isTrue();
    }

    @Test
    @DisplayName("Should return stock by batch report data from batch repository")
    void shouldReturnStockByBatchReportDataFromBatchRepository() {
        FakeBatchRepository batchRepository = new FakeBatchRepository();

        ReportService service = new ReportService(
                new FakeBillRepository(),
                batchRepository,
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        );

        List<StockByBatchReportItem> result = service.getStockByBatchReportData();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(StockByBatchReportItem::getItemCode)
                .containsExactly("APPLE001", "MILK001");

        assertThat(batchRepository.stockByBatchCalled).isTrue();
    }

    @Test
    @DisplayName("Should return reorder report data from stock repository")
    void shouldReturnReorderReportDataFromStockRepository() {
        FakeStockRepository stockRepository = new FakeStockRepository();

        ReportService service = new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                stockRepository
        );

        List<StockItem> result = service.getReorderReportData();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(StockItem::getItemCode)
                .containsExactly("APPLE001", "BREAD001");

        assertThat(stockRepository.reorderReportCalled).isTrue();
        assertThat(stockRepository.lastThreshold).isEqualTo(50);
    }

    @Test
    @DisplayName("Should return current report period label")
    void shouldReturnCurrentReportPeriodLabel() {
        ReportService service = new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        );

        assertThat(service.getReportPeriodLabel()).isEqualTo(LocalDate.now().toString());
    }

    @Test
    @DisplayName("Should reject null bill repository")
    void shouldRejectNullBillRepository() {
        assertThatThrownBy(() -> new ReportService(
                null,
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        )).isInstanceOf(NullPointerException.class)
                .hasMessage("BillRepository cannot be null");
    }

    @Test
    @DisplayName("Should reject null batch repository")
    void shouldRejectNullBatchRepository() {
        assertThatThrownBy(() -> new ReportService(
                new FakeBillRepository(),
                null,
                new FakeItemRepository(),
                new FakeMovementRepository(),
                new FakeStockRepository()
        )).isInstanceOf(NullPointerException.class)
                .hasMessage("BatchRepository cannot be null");
    }

    @Test
    @DisplayName("Should reject null item repository")
    void shouldRejectNullItemRepository() {
        assertThatThrownBy(() -> new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                null,
                new FakeMovementRepository(),
                new FakeStockRepository()
        )).isInstanceOf(NullPointerException.class)
                .hasMessage("ItemRepository cannot be null");
    }

    @Test
    @DisplayName("Should reject null movement repository")
    void shouldRejectNullMovementRepository() {
        assertThatThrownBy(() -> new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                new FakeItemRepository(),
                null,
                new FakeStockRepository()
        )).isInstanceOf(NullPointerException.class)
                .hasMessage("MovementRepository cannot be null");
    }

    @Test
    @DisplayName("Should reject null stock repository")
    void shouldRejectNullStockRepository() {
        assertThatThrownBy(() -> new ReportService(
                new FakeBillRepository(),
                new FakeBatchRepository(),
                new FakeItemRepository(),
                new FakeMovementRepository(),
                null
        )).isInstanceOf(NullPointerException.class)
                .hasMessage("StockRepository cannot be null");
    }

    static class FakeBillRepository implements BillRepository {

        boolean salesReportCalled = false;
        boolean revenueReportCalled = false;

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
            return List.of();
        }

        @Override
        public void deleteById(Long id) {
        }

        @Override
        public List<SalesReportItem> getSalesData(String startDate, String endDate) {
            salesReportCalled = true;
            return List.of(
                    new SalesReportItem("APPLE001", 5, 500.00),
                    new SalesReportItem("MILK001", 3, 750.00)
            );
        }

        @Override
        public List<RevenueReportItem> getRevenueData(String startDate, String endDate) {
            revenueReportCalled = true;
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

    static class FakeItemRepository implements ItemRepository {

        @Override
        public Item save(Item item) {
            return item;
        }

        @Override
        public Optional<Item> findByCode(String code) {
            return Optional.empty();
        }

        @Override
        public List<Item> findAll() {
            return List.of();
        }

        @Override
        public void deleteByCode(String code) {
        }

        @Override
        public boolean existsByCode(String code) {
            return false;
        }
    }

    static class FakeMovementRepository implements MovementRepository {

        boolean stockMovementReportCalled = false;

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
            stockMovementReportCalled = true;
            return List.of(
                    new StockMovementReportItem("APPLE001", "MAIN_STORE", "SHELF", 40, "2026-05-01"),
                    new StockMovementReportItem("MILK001", "MAIN_STORE", "WEBSITE", 20, "2026-05-01")
            );
        }
    }

    static class FakeStockRepository implements StockRepository {

        boolean reorderReportCalled = false;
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
            reorderReportCalled = true;
            lastThreshold = threshold;

            return List.of(
                    new StockItem("APPLE001", "Red Apple", 5, 2, 10),
                    new StockItem("BREAD001", "White Bread", 3, 1, 8)
            );
        }
    }
}