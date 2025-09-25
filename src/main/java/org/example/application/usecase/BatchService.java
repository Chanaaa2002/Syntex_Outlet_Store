package org.example.application.usecase;

import org.example.application.ports.in.BatchUseCase;
import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Batch;
import java.time.LocalDate;
import java.util.List;

public class BatchService implements BatchUseCase {
    private final BatchRepository batchRepository;

    public BatchService(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    public Batch addBatch(String itemCode, LocalDate purchasedOn, int qtyInitial, LocalDate expiresOn) {
        // Generate a new ID - in real implementation this would be handled by the database
        long id = System.currentTimeMillis();
        Batch batch = new Batch(id, itemCode, purchasedOn, qtyInitial, qtyInitial, expiresOn);
        return batchRepository.save(batch);
    }

    @Override
    public List<Batch> findByItemCode(String itemCode) {
        return batchRepository.findByItemCodeOrderByExpiry(itemCode);
    }

    @Override
    public Batch updateBatchQuantity(long batchId, int newQuantity) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found: " + batchId));
        Batch updatedBatch = batch.withQtyAvailable(newQuantity);
        return batchRepository.save(updatedBatch);
    }

    // Method expected by integration test
    public Batch createBatch(String itemCode, LocalDate purchasedOn, int quantity, LocalDate expiresOn) {
        return addBatch(itemCode, purchasedOn, quantity, expiresOn);
    }
}
