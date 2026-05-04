package org.example.application.usecase;

import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.MovementRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.policy.ExpiryFirstFefoPicker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("MoveStockService Tests")
class MoveStockServiceTest {

    @Test
    @DisplayName("Should move stock using FEFO earliest expiry batch first")
    void shouldMoveStockUsingFefoEarliestExpiryBatchFirst() {
        FakeBatchRepository batchRepository = new FakeBatchRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();
        FakeMovementRepository movementRepository = new FakeMovementRepository();

        LocalDate today = LocalDate.now();

        Batch laterExpiryBatch = new Batch(
                1L,
                "MILK001",
                today.minusDays(5),
                30,
                30,
                today.plusDays(10)
        );

        Batch earlierExpiryBatch = new Batch(
                2L,
                "MILK001",
                today.minusDays(1),
                10,
                10,
                today.plusDays(2)
        );

        batchRepository.save(laterExpiryBatch);
        batchRepository.save(earlierExpiryBatch);

        MoveStockService service = new MoveStockService(
                batchRepository,
                stockRepository,
                movementRepository,
                new ExpiryFirstFefoPicker()
        );

        service.move("MILK001", 25, StockLocation.SHELF);

        assertThat(batchRepository.findById(2L).get().getQtyAvailable()).isEqualTo(0);
        assertThat(batchRepository.findById(1L).get().getQtyAvailable()).isEqualTo(15);

        assertThat(stockRepository.getQty("MILK001", StockLocation.SHELF)).isEqualTo(25);

        assertThat(movementRepository.movedQuantities).containsExactly(10, 15);
        assertThat(movementRepository.movedLocations).containsExactly(StockLocation.SHELF, StockLocation.SHELF);
    }

    @Test
    @DisplayName("Should move stock from main batches to website inventory")
    void shouldMoveStockFromMainBatchesToWebsiteInventory() {
        FakeBatchRepository batchRepository = new FakeBatchRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();
        FakeMovementRepository movementRepository = new FakeMovementRepository();

        LocalDate today = LocalDate.now();

        Batch batch = new Batch(
                10L,
                "TEA001",
                today.minusDays(2),
                40,
                40,
                today.plusDays(20)
        );

        batchRepository.save(batch);

        MoveStockService service = new MoveStockService(
                batchRepository,
                stockRepository,
                movementRepository,
                new ExpiryFirstFefoPicker()
        );

        service.move("TEA001", 15, StockLocation.WEBSITE);

        assertThat(batchRepository.findById(10L).get().getQtyAvailable()).isEqualTo(25);
        assertThat(stockRepository.getQty("TEA001", StockLocation.WEBSITE)).isEqualTo(15);

        assertThat(movementRepository.movedQuantities).containsExactly(15);
        assertThat(movementRepository.movedLocations).containsExactly(StockLocation.WEBSITE);
    }

    @Test
    @DisplayName("Should reject zero quantity")
    void shouldRejectZeroQuantity() {
        MoveStockService service = new MoveStockService(
                new FakeBatchRepository(),
                new FakeStockRepository(),
                new FakeMovementRepository(),
                new ExpiryFirstFefoPicker()
        );

        assertThatThrownBy(() -> service.move("APPLE001", 0, StockLocation.SHELF))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Quantity must be positive");
    }

    @Test
    @DisplayName("Should reject negative quantity")
    void shouldRejectNegativeQuantity() {
        MoveStockService service = new MoveStockService(
                new FakeBatchRepository(),
                new FakeStockRepository(),
                new FakeMovementRepository(),
                new ExpiryFirstFefoPicker()
        );

        assertThatThrownBy(() -> service.move("APPLE001", -5, StockLocation.SHELF))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Quantity must be positive");
    }

    @Test
    @DisplayName("Should throw error when stock is insufficient")
    void shouldThrowErrorWhenStockIsInsufficient() {
        FakeBatchRepository batchRepository = new FakeBatchRepository();

        Batch batch = new Batch(
                1L,
                "BREAD001",
                LocalDate.now(),
                5,
                5,
                LocalDate.now().plusDays(3)
        );

        batchRepository.save(batch);

        MoveStockService service = new MoveStockService(
                batchRepository,
                new FakeStockRepository(),
                new FakeMovementRepository(),
                new ExpiryFirstFefoPicker()
        );

        assertThatThrownBy(() -> service.move("BREAD001", 10, StockLocation.WEBSITE))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient stock available");
    }

    @Test
    @DisplayName("Should throw error when no batches are available")
    void shouldThrowErrorWhenNoBatchesAreAvailable() {
        MoveStockService service = new MoveStockService(
                new FakeBatchRepository(),
                new FakeStockRepository(),
                new FakeMovementRepository(),
                new ExpiryFirstFefoPicker()
        );

        assertThatThrownBy(() -> service.move("RICE001", 10, StockLocation.SHELF))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient stock available");
    }

    static class FakeBatchRepository implements BatchRepository {

        private final Map<Long, Batch> batches = new LinkedHashMap<>();

        @Override
        public Batch save(Batch batch) {
            batches.put(batch.getId(), batch);
            return batch;
        }

        @Override
        public Optional<Batch> findById(Long id) {
            return Optional.ofNullable(batches.get(id));
        }

        @Override
        public List<Batch> findByItemCodeOrderByExpiry(String itemCode) {
            return batches.values()
                    .stream()
                    .filter(batch -> batch.getItemCode().equals(itemCode))
                    .toList();
        }

        @Override
        public List<Batch> findByItemCode(String itemCode) {
            return findByItemCodeOrderByExpiry(itemCode);
        }

        @Override
        public List<Batch> findAll() {
            return new ArrayList<>(batches.values());
        }

        @Override
        public void deleteById(Long id) {
            batches.remove(id);
        }

        @Override
        public void update(Long id, LocalDate purchasedOn, int qtyInitial, int qtyAvailable, LocalDate expiresOn) {
            Batch oldBatch = batches.get(id);
            batches.put(id, new Batch(id, oldBatch.getItemCode(), purchasedOn, qtyInitial, qtyAvailable, expiresOn));
        }

        @Override
        public int decreaseAvailable(Long id, int amount) {
            Batch oldBatch = batches.get(id);

            if (oldBatch == null) {
                throw new RuntimeException("Batch not found");
            }

            if (oldBatch.getQtyAvailable() < amount) {
                throw new RuntimeException("Insufficient batch quantity");
            }

            int newQty = oldBatch.getQtyAvailable() - amount;

            Batch updatedBatch = new Batch(
                    oldBatch.getId(),
                    oldBatch.getItemCode(),
                    oldBatch.getPurchasedOn(),
                    oldBatch.getQtyInitial(),
                    newQty,
                    oldBatch.getExpiresOn()
            );

            batches.put(id, updatedBatch);
            return newQty;
        }

        @Override
        public List<StockByBatchReportItem> getStockByBatch() {
            return List.of();
        }
    }

    static class FakeStockRepository implements StockRepository {

        private final Map<String, Map<StockLocation, Integer>> stock = new HashMap<>();

        @Override
        public void add(String itemCode, StockLocation location, int quantity) {
            stock.putIfAbsent(itemCode, new EnumMap<>(StockLocation.class));
            Map<StockLocation, Integer> locationStock = stock.get(itemCode);
            locationStock.put(location, locationStock.getOrDefault(location, 0) + quantity);
        }

        @Override
        public int getQty(String itemCode, StockLocation location) {
            return stock.getOrDefault(itemCode, Map.of())
                    .getOrDefault(location, 0);
        }

        @Override
        public void updateStock(String itemCode, StockLocation location, int quantity) {
            stock.putIfAbsent(itemCode, new EnumMap<>(StockLocation.class));
            stock.get(itemCode).put(location, quantity);
        }

        @Override
        public int getStockLevel(String itemCode, StockLocation location) {
            return getQty(itemCode, location);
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
            return List.of();
        }
    }

    static class FakeMovementRepository implements MovementRepository {

        private final List<Integer> movedQuantities = new ArrayList<>();
        private final List<StockLocation> movedLocations = new ArrayList<>();

        @Override
        public void recordStockIn(String itemCode, int quantity, StockLocation location, LocalDateTime dateTime, String description) {
            movedQuantities.add(quantity);
            movedLocations.add(location);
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
            return List.of();
        }
    }
}