package org.example.domain.model;

public class BillLine {
    private final String code;
    private final String name;
    private final double unitPrice;
    private final int qty;
    private final double discountPct;

    public BillLine(String code, String name, double unitPrice, int qty, double discountPct) {
        this.code = code;
        this.name = name;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.discountPct = discountPct;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQty() { return qty; }
    public double getDiscountPct() { return discountPct; }
}
