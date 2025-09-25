package org.example.application.ports.in;

public interface DiscountUseCase {
    void setForBatch(long batchId, double percent);
}
