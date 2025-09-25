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

    // Method used by MoveStockService
    void update(Long id, LocalDate purchasedOn, int qtyInitial, int qtyAvailable, LocalDate expiresOn);

    // Method used by StockByBatchReportService
    List<StockByBatchReportItem> getStockByBatch();
}
