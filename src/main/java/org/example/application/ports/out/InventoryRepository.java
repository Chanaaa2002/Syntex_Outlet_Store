package org.example.application.ports.out;

import org.example.domain.enums.StockLocation;

public interface InventoryRepository {
    void addStock(String itemCode, int quantity, StockLocation location);
    void removeStock(String itemCode, int quantity, StockLocation location);
    int getStock(String itemCode, StockLocation location);
    boolean hasEnoughStock(String itemCode, int quantity, StockLocation location);
}
