package org.example.application.usecase;

import org.example.application.ports.in.DiscountUseCase;
import org.example.application.ports.out.DiscountRepository;

public class DiscountService implements DiscountUseCase {
    private final DiscountRepository repo;
    public DiscountService(DiscountRepository repo) { this.repo = repo; }
    @Override public void setForBatch(long batchId, double percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("0..100");
        repo.setBatchDiscount(batchId, percent);
    }
}
