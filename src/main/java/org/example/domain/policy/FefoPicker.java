package org.example.domain.policy;

import org.example.domain.model.Batch;
import java.util.List;

public interface FefoPicker {
    List<Batch> pickBatches(List<Batch> availableBatches, int requiredQuantity);
}
