package org.example.infrastructure.persistence;

import org.example.application.ports.out.StockRepository;
import org.example.domain.model.Reports.StockItem;
import org.example.domain.enums.StockLocation;
import org.example.infrastructure.config.Database;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class DatabaseStockRepository implements StockRepository {
    // In-memory storage for demonstration (replace with actual database operations)
    private final Map<String, Map<StockLocation, Integer>> stockLevels = new ConcurrentHashMap<>();

    public DatabaseStockRepository(Database database) {
        // Database connection can be used when implementing actual database operations
    }

    @Override
    public void add(String itemCode, StockLocation location, int quantity) {
        Map<StockLocation, Integer> itemStocks = stockLevels.computeIfAbsent(itemCode, k -> new ConcurrentHashMap<>());
        int currentQty = itemStocks.getOrDefault(location, 0);
        itemStocks.put(location, currentQty + quantity);
    }

    @Override
    public int getQty(String itemCode, StockLocation location) {
        return stockLevels.getOrDefault(itemCode, new ConcurrentHashMap<>())
                          .getOrDefault(location, 0);
    }

    @Override
    public void updateStock(String itemCode, StockLocation location, int quantity) {
        stockLevels.computeIfAbsent(itemCode, k -> new ConcurrentHashMap<>())
                   .put(location, quantity);
    }

    @Override
    public int getStockLevel(String itemCode, StockLocation location) {
        return getQty(itemCode, location);
    }

    @Override
    public List<StockItem> getAllStockLevels() {
        List<StockItem> result = new ArrayList<>();
        for (Map.Entry<String, Map<StockLocation, Integer>> entry : stockLevels.entrySet()) {
            String itemCode = entry.getKey();
            Map<StockLocation, Integer> locations = entry.getValue();

            int qtyShelf = locations.getOrDefault(StockLocation.SHELF, 0);
            int qtyStore = locations.getOrDefault(StockLocation.MAIN_STORE, 0);
            int qtyMain = locations.getOrDefault(StockLocation.WEBSITE, 0);

            result.add(new StockItem(itemCode, itemCode, qtyShelf, qtyStore, qtyMain));
        }
        return result;
    }

    @Override
    public List<StockItem> getStockByLocation(StockLocation location) {
        List<StockItem> result = new ArrayList<>();
        for (Map.Entry<String, Map<StockLocation, Integer>> entry : stockLevels.entrySet()) {
            String itemCode = entry.getKey();
            Integer quantity = entry.getValue().get(location);
            if (quantity != null) {
                int qtyShelf = location == StockLocation.SHELF ? quantity : 0;
                int qtyStore = location == StockLocation.MAIN_STORE ? quantity : 0;
                int qtyMain = location == StockLocation.WEBSITE ? quantity : 0;

                result.add(new StockItem(itemCode, itemCode, qtyShelf, qtyStore, qtyMain));
            }
        }
        return result;
    }

    @Override
    public List<StockItem> getLowStockItems() {
        // Return items with stock level below 10 (example threshold)
        return getAllStockLevels().stream()
                .filter(item -> getTotalQuantity(item) < 10)
                .toList();
    }

    @Override
    public List<StockItem> getStockBelowThreshold(int threshold) {
        return getAllStockLevels().stream()
                .filter(item -> getTotalQuantity(item) < threshold)
                .toList();
    }

    private int getTotalQuantity(StockItem item) {
        return item.getQtyShelf() + item.getQtyStore() + item.getQtyMain();
    }
}
