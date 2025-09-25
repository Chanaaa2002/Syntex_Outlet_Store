package org.example.domain.model.Reports;

public class StockByBatchReportItem {
    private String itemCode;
    private String batchId;
    private int quantity;

    public StockByBatchReportItem(String itemCode, String batchId, int quantity) {
        this.itemCode = itemCode;
        this.batchId = batchId;
        this.quantity = quantity;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getBatchId() {
        return batchId;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return "StockByBatchReportItem{" +
                "itemCode='" + itemCode + '\'' +
                ", batchId='" + batchId + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
