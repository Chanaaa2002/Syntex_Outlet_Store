package org.example.infrastructure.persistence;

import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Batch;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.infrastructure.config.Database;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Comparator;

public class DatabaseBatchRepository implements BatchRepository {
    private final Database database;
    // In-memory storage for demonstration (replace with actual database operations)
    private final Map<Long, Batch> batches = new ConcurrentHashMap<>();

    public DatabaseBatchRepository(Database database) {
        this.database = database;
    }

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
        return batches.values().stream()
                .filter(batch -> itemCode.equals(batch.getItemCode()))
                .filter(batch -> batch.getQtyAvailable() > 0)
                .sorted(Comparator.comparing(batch ->
                    batch.getExpiresOn() == null ? java.time.LocalDate.MAX : batch.getExpiresOn()))
                .toList();
    }

    @Override
    public List<Batch> findByItemCode(String itemCode) {
        return batches.values().stream()
                .filter(batch -> itemCode.equals(batch.getItemCode()))
                .toList();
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
        Batch existingBatch = batches.get(id);
        if (existingBatch != null) {
            Batch updatedBatch = new Batch(id, existingBatch.getItemCode(), purchasedOn, qtyInitial, qtyAvailable, expiresOn);
            batches.put(id, updatedBatch);
        }
    }

    @Override
    public List<StockByBatchReportItem> getStockByBatch() {
        List<StockByBatchReportItem> result = new ArrayList<>();
        for (Batch batch : batches.values()) {
            if (batch.getQtyAvailable() > 0) {
                result.add(new StockByBatchReportItem(
                    batch.getItemCode(),
                    String.valueOf(batch.getId()),
                    batch.getQtyAvailable()
                ));
            }
        }
        return result;
    }
}
