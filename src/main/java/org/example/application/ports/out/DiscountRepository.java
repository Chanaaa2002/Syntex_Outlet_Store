package org.example.application.ports.out;

public interface DiscountRepository {
    Double getBatchDiscount(Long batchId);
    void setBatchDiscount(Long batchId, Double discountPercentage);
    void removeBatchDiscount(Long batchId);
}
