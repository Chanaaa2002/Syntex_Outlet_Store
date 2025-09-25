package org.example.domain.model.Reports;

public class SalesReportItem {
    private String itemCode;      // Item code
    private int quantitySold;     // Quantity sold
    private double totalSales;    // Total sales value for the item

    // Constructor to initialize the fields
    public SalesReportItem(String itemCode, int quantitySold, double totalSales) {
        this.itemCode = itemCode;
        this.quantitySold = quantitySold;
        this.totalSales = totalSales;
    }

    // Getters and setters for each field
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public double getRevenue() {
        return totalSales;  // Renamed getTotalSales to getRevenue
    }

    public void setRevenue(double totalSales) {
        this.totalSales = totalSales;  // Set revenue as totalSales
    }

    @Override
    public String toString() {
        return "SalesReportItem{" +
                "itemCode='" + itemCode + '\'' +
                ", quantitySold=" + quantitySold +
                ", totalSales=" + totalSales +
                '}';
    }
}
