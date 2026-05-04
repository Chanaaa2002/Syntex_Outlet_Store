package org.example.application.ports.in;

import org.example.domain.model.Batch;
import java.time.LocalDate;
import java.util.List;

public interface BatchUseCase {
    Batch addBatch(String itemCode, LocalDate purchasedOn, int qtyInitial, LocalDate expiresOn);
    List<Batch> findByItemCode(String itemCode);
    Batch updateBatchQuantity(long batchId, int newQuantity);
        List<Batch> findAll();
}
