package org.example.infrastructure.persistence;

import org.example.application.ports.out.DiscountRepository;
import org.example.infrastructure.config.Database;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class DatabaseDiscountRepository implements DiscountRepository {
    private final Database database;
    // In-memory storage for demonstration (replace with actual database operations)
    private final Map<Long, Double> batchDiscounts = new ConcurrentHashMap<>();

    public DatabaseDiscountRepository(Database database) {
        this.database = database;
    }

    @Override
    public Double getBatchDiscount(Long batchId) {
        return batchDiscounts.get(batchId);
    }

    @Override
    public void setBatchDiscount(Long batchId, Double discountPercentage) {
        if (discountPercentage != null && discountPercentage > 0) {
            batchDiscounts.put(batchId, discountPercentage);
        }
    }

    @Override
    public void removeBatchDiscount(Long batchId) {
        batchDiscounts.remove(batchId);
    }
}
