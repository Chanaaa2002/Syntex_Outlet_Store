package org.example.application.ports.out;

import org.example.domain.model.Reports.StockItem;
import org.example.domain.enums.StockLocation;
import java.util.List;

public interface StockRepository {
    // Methods used by MoveStockService
    void add(String itemCode, StockLocation location, int quantity);

    // Methods used by ReportService
    int getQty(String itemCode, StockLocation location);

    // Original methods
    void updateStock(String itemCode, StockLocation location, int quantity);
    int getStockLevel(String itemCode, StockLocation location);
    List<StockItem> getAllStockLevels();
    List<StockItem> getStockByLocation(StockLocation location);
    List<StockItem> getLowStockItems();

    // Method used by ReorderReportService
    List<StockItem> getStockBelowThreshold(int threshold);
}
