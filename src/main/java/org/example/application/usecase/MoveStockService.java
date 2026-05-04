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

        // Pre-check total available and fail fast with detailed info if insufficient
        int totalAvailable = 0;
        StringBuilder batchesInfo = new StringBuilder();
        for (Batch b : availableBatches) {
            totalAvailable += b.getQtyAvailable();
            batchesInfo.append("#").append(b.getId()).append("=").append(b.getQtyAvailable()).append(", ");
        }
        if (!availableBatches.isEmpty() && batchesInfo.length() >= 2) batchesInfo.setLength(batchesInfo.length() - 2);

        if (totalAvailable < qty) {
            throw new RuntimeException("Insufficient stock available. Missing: " + (qty - totalAvailable) +
                    ". Available: " + totalAvailable +
                    (availableBatches.isEmpty() ? "" : ". Batches: " + batchesInfo));
        }

        List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, qty);

        int remainingToMove = qty;

        for (Batch batch : selectedBatches) {
            if (remainingToMove <= 0) break;

            int availableInBatch = batch.getQtyAvailable();
            if (availableInBatch <= 0) continue;

            int toTakeFromBatch = Math.min(remainingToMove, availableInBatch);

            // Update batch quantity
            int expectedQtyAfter = batch.getQtyAvailable() - toTakeFromBatch;
            // Atomically decrease available qty in DB and get the persisted value back
            int persistedQty;
            try {
                persistedQty = batchRepo.decreaseAvailable(batch.getId(), toTakeFromBatch);
            } catch (RuntimeException ex) {
                throw new RuntimeException("Failed to persist batch update for id=" + batch.getId() + ": " + ex.getMessage(), ex);
            }
            if (persistedQty != expectedQtyAfter) {
                throw new RuntimeException("Failed to persist batch update for id=" + batch.getId() + ": expected qty_available=" + expectedQtyAfter + " but was=" + persistedQty);
            }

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

        // After moving stock to SHELF or WEBSITE, sync MAIN_STORE with remaining batch quantity
        int remainingMainStoreQty = batchRepo.findByItemCode(itemCode)
                .stream()
                .mapToInt(Batch::getQtyAvailable)
                .sum();

        stockRepo.updateStock(itemCode, StockLocation.MAIN_STORE, remainingMainStoreQty);
    }

}
