package org.example.domain.model.Reports;


public class RevenueReportItem {
    private String itemCode;
    private double revenue;

    public RevenueReportItem(String itemCode, double revenue) {
        this.itemCode = itemCode;
        this.revenue = revenue;
    }

    public String getItemCode() {
        return itemCode;
    }

    public double getRevenue() {
        return revenue;
    }

    @Override
    public String toString() {
        return "RevenueReportItem{" +
                "itemCode='" + itemCode + '\'' +
                ", revenue=" + revenue +
                '}';
    }
}
