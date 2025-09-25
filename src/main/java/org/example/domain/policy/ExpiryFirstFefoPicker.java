package org.example.domain.policy;

import org.example.domain.model.Batch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExpiryFirstFefoPicker implements FefoPicker {

    @Override
    public List<Batch> pickBatches(List<Batch> availableBatches, int requiredQuantity) {
        List<Batch> selectedBatches = new ArrayList<>();
        int remainingQuantity = requiredQuantity;

        // Sort batches by expiry date (FEFO - First Expired, First Out)
        // Batches with null expiry dates are considered last
        List<Batch> sortedBatches = availableBatches.stream()
                .filter(batch -> batch.getQtyAvailable() > 0)
                .sorted(Comparator.comparing(batch -> batch.getExpiresOn() == null ?
                        java.time.LocalDate.MAX : batch.getExpiresOn()))
                .toList();

        for (Batch batch : sortedBatches) {
            if (remainingQuantity <= 0) break;

            int availableInBatch = batch.getQtyAvailable();
            if (availableInBatch > 0) {
                selectedBatches.add(batch);
                remainingQuantity -= availableInBatch;
            }
        }

        return selectedBatches;
    }
}
