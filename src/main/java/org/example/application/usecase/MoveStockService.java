package org.example.application.usecase;

import org.example.application.ports.in.MoveStockUseCase;
import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.StockRepository;
import org.example.application.ports.out.MovementRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.policy.FefoPicker;

import java.time.LocalDateTime;
import java.util.List;

public class MoveStockService implements MoveStockUseCase {
    private final BatchRepository batchRepo;
    private final StockRepository stockRepo;
    private final MovementRepository moveRepo;
    private final FefoPicker fefoPicker;

    public MoveStockService(BatchRepository batchRepo, StockRepository stockRepo,
                           MovementRepository moveRepo, FefoPicker fefoPicker) {
        this.batchRepo = batchRepo;
        this.stockRepo = stockRepo;
        this.moveRepo = moveRepo;
        this.fefoPicker = fefoPicker;
    }

    @Override
    public void move(String itemCode, int qty, StockLocation destination) {
        if (qty <= 0) {
            throw new RuntimeException("Quantity must be positive");
        }

        // Get available batches and use FEFO picker to select which ones to use
        List<Batch> availableBatches = batchRepo.findByItemCodeOrderByExpiry(itemCode);
        List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, qty);

        int remainingToMove = qty;

        for (Batch batch : selectedBatches) {
            if (remainingToMove <= 0) break;

            int availableInBatch = batch.getQtyAvailable();
            if (availableInBatch <= 0) continue;

            int toTakeFromBatch = Math.min(remainingToMove, availableInBatch);

            // Update batch quantity
            batchRepo.update(batch.getId(), batch.getPurchasedOn(),
                           batch.getQtyInitial(),
                           batch.getQtyAvailable() - toTakeFromBatch,
                           batch.getExpiresOn());

            // Add to destination inventory using correct method name
            stockRepo.add(itemCode, destination, toTakeFromBatch);

            // Record movement
            moveRepo.recordStockIn(itemCode, toTakeFromBatch, destination,
                                 LocalDateTime.now(), "Moved from storage to " + destination);

            remainingToMove -= toTakeFromBatch;
        }

        if (remainingToMove > 0) {
            throw new RuntimeException("Insufficient stock available. Missing: " + remainingToMove);
        }
    }
}
