package org.example.application.ports.out;

import org.example.domain.model.Batch;
import org.example.domain.model.Reports.StockByBatchReportItem;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

public interface BatchRepository {
    Batch save(Batch batch);
    Optional<Batch> findById(Long id);
    List<Batch> findByItemCodeOrderByExpiry(String itemCode);
    List<Batch> findByItemCode(String itemCode);
    List<Batch> findAll();
    void deleteById(Long id);


    void update(Long id, LocalDate purchasedOn, int qtyInitial, int qtyAvailable, LocalDate expiresOn);

    /**
     * Atomically decrease the available quantity for a batch by the given amount.
     * Returns the new qty_available after decrement. Throws RuntimeException if
     * the operation failed (e.g., insufficient stock or DB error).
     */
    int decreaseAvailable(Long id, int amount);


    List<StockByBatchReportItem> getStockByBatch();
}
