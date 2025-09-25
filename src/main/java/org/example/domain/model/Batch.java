package org.example.domain.model;

import java.time.LocalDate;

public class Batch {
    private final long id;
    private final String itemCode;
    private final LocalDate purchasedOn;
    private final int qtyInitial;
    private final int qtyAvailable;
    private final LocalDate expiresOn;

    public Batch(long id, String itemCode, LocalDate purchasedOn,
                 int qtyInitial, int qtyAvailable, LocalDate expiresOn) {
        this.id = id; this.itemCode = itemCode; this.purchasedOn = purchasedOn;
        this.qtyInitial = qtyInitial; this.qtyAvailable = qtyAvailable; this.expiresOn = expiresOn;
    }
    public long getId() { return id; }
    public String getItemCode() { return itemCode; }
    public LocalDate getPurchasedOn() { return purchasedOn; }
    public int getQtyInitial() { return qtyInitial; }
    public int getQtyAvailable() { return qtyAvailable; }
    public LocalDate getExpiresOn() { return expiresOn; }

    public Batch withQtyAvailable(int newQty) {
        return new Batch(id, itemCode, purchasedOn, qtyInitial, newQty, expiresOn);
    }
}
