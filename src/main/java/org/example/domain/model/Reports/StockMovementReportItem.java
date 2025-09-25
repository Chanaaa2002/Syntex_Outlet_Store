package org.example.domain.model.Reports;

public class StockMovementReportItem {
    private String itemCode;
    private String fromLocation;
    private String toLocation;
    private int quantityMoved;
    private String date;

    // Constructor
    public StockMovementReportItem(String itemCode, String fromLocation, String toLocation, int quantityMoved, String date) {
        this.itemCode = itemCode;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.quantityMoved = quantityMoved;
        this.date = date;
    }

    // Getters and setters
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getFromLocation() {
        return fromLocation;
    }

    public void setFromLocation(String fromLocation) {
        this.fromLocation = fromLocation;
    }

    public String getToLocation() {
        return toLocation;
    }

    public void setToLocation(String toLocation) {
        this.toLocation = toLocation;
    }

    public int getQuantityMoved() {
        return quantityMoved;
    }

    public void setQuantityMoved(int quantityMoved) {
        this.quantityMoved = quantityMoved;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
