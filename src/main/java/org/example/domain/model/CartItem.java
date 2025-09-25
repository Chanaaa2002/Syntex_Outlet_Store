package org.example.domain.model;

public class CartItem {
    private final String code;
    private final String name;
    private final double unitPrice;
    private final int qty;
    private final double discPct;    // percent 0..100
    private final double discAmt;    // money for the line
    private final double lineTotal;  // after discount

    public CartItem(String code, String name, double unitPrice, int qty, double discPct) {
        this.code = code;
        this.name = name;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.discPct = discPct;
        double gross = unitPrice * qty;
        this.discAmt = round2(gross * (discPct/100.0));
        this.lineTotal = round2(gross - this.discAmt);
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQty() { return qty; }
    public double getDiscPct() { return discPct; }
    public double getDiscAmt() { return discAmt; }
    public double getLineTotal() { return lineTotal; }

    public CartItem withQty(int newQty){ return new CartItem(code, name, unitPrice, newQty, discPct); }
}
