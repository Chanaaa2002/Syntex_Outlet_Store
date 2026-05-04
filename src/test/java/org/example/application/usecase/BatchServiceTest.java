package org.example.application.usecase;

import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Batch;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("BatchService Tests")
class BatchServiceTest {

    @Test
    @DisplayName("Should add batch successfully")
    void shouldAddBatchSuccessfully() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        LocalDate purchasedOn = LocalDate.now();
        LocalDate expiresOn = purchasedOn.plusDays(10);

        Batch batch = service.addBatch("MILK001", purchasedOn, 50, expiresOn);

        assertThat(batch.getId()).isEqualTo(1L);
        assertThat(batch.getItemCode()).isEqualTo("MILK001");
        assertThat(batch.getPurchasedOn()).isEqualTo(purchasedOn);
        assertThat(batch.getQtyInitial()).isEqualTo(50);
        assertThat(batch.getQtyAvailable()).isEqualTo(50);
        assertThat(batch.getExpiresOn()).isEqualTo(expiresOn);
    }

    @Test
    @DisplayName("Should find batches by item code ordered by expiry")
    void shouldFindBatchesByItemCodeOrderedByExpiry() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        LocalDate today = LocalDate.now();

        service.addBatch("APPLE001", today.minusDays(5), 30, today.plusDays(10));
        service.addBatch("APPLE001", today.minusDays(1), 20, today.plusDays(2));
        service.addBatch("BREAD001", today, 15, today.plusDays(1));

        List<Batch> appleBatches = service.findByItemCode("APPLE001");

        assertThat(appleBatches).hasSize(2);
        assertThat(appleBatches.get(0).getExpiresOn()).isEqualTo(today.plusDays(2));
        assertThat(appleBatches.get(1).getExpiresOn()).isEqualTo(today.plusDays(10));
    }

    @Test
    @DisplayName("Should update batch available quantity")
    void shouldUpdateBatchAvailableQuantity() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        LocalDate today = LocalDate.now();

        Batch batch = service.addBatch("RICE001", today, 100, today.plusDays(30));

        Batch updated = service.updateBatchQuantity(batch.getId(), 40);

        assertThat(updated.getQtyAvailable()).isEqualTo(40);
        assertThat(repository.findById(batch.getId()).get().getQtyAvailable()).isEqualTo(40);
    }

    @Test
    @DisplayName("Should throw error when updating missing batch")
    void shouldThrowErrorWhenUpdatingMissingBatch() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        assertThatThrownBy(() -> service.updateBatchQuantity(999L, 20))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Batch not found: 999");
    }

    @Test
    @DisplayName("createBatch should call addBatch behavior")
    void createBatchShouldCallAddBatchBehavior() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        LocalDate today = LocalDate.now();

        Batch batch = service.createBatch("TEA001", today, 25, today.plusDays(15));

        assertThat(batch.getItemCode()).isEqualTo("TEA001");
        assertThat(batch.getQtyInitial()).isEqualTo(25);
        assertThat(batch.getQtyAvailable()).isEqualTo(25);
    }

    @Test
    @DisplayName("Should return all batches")
    void shouldReturnAllBatches() {
        FakeBatchRepository repository = new FakeBatchRepository();
        BatchService service = new BatchService(repository);

        LocalDate today = LocalDate.now();

        service.addBatch("APPLE001", today, 10, today.plusDays(5));
        service.addBatch("MILK001", today, 20, today.plusDays(7));

        List<Batch> batches = service.findAll();

        assertThat(batches).hasSize(2);
        assertThat(batches)
                .extracting(Batch::getItemCode)
                .containsExactlyInAnyOrder("APPLE001", "MILK001");
    }

    static class FakeBatchRepository implements BatchRepository {

        private final Map<Long, Batch> batches = new LinkedHashMap<>();
        private long nextId = 1L;

        @Override
        public Batch save(Batch batch) {
            Batch batchToSave = batch;

            if (batch.getId() == 0L) {
                batchToSave = new Batch(
                        nextId++,
                        batch.getItemCode(),
                        batch.getPurchasedOn(),
                        batch.getQtyInitial(),
                        batch.getQtyAvailable(),
                        batch.getExpiresOn()
                );
            }

            batches.put(batchToSave.getId(), batchToSave);
            return batchToSave;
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
                    .sorted(Comparator
                            .comparing(Batch::getExpiresOn)
                            .thenComparing(Batch::getPurchasedOn))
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

            if (oldBatch == null) {
                throw new RuntimeException("Batch not found");
            }

            Batch updated = new Batch(
                    id,
                    oldBatch.getItemCode(),
                    purchasedOn,
                    qtyInitial,
                    qtyAvailable,
                    expiresOn
            );

            batches.put(id, updated);
        }

        @Override
        public int decreaseAvailable(Long id, int amount) {
            Batch oldBatch = batches.get(id);

            if (oldBatch == null) {
                throw new RuntimeException("Batch not found");
            }

            int newQty = oldBatch.getQtyAvailable() - amount;

            Batch updated = new Batch(
                    oldBatch.getId(),
                    oldBatch.getItemCode(),
                    oldBatch.getPurchasedOn(),
                    oldBatch.getQtyInitial(),
                    newQty,
                    oldBatch.getExpiresOn()
            );

            batches.put(id, updated);
            return newQty;
        }

        @Override
        public List<StockByBatchReportItem> getStockByBatch() {
            return List.of();
        }
    }
}