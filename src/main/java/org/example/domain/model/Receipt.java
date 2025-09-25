package org.example.domain.model;

import java.time.LocalDate;
import java.util.List;

public class Receipt {
    private final long id;
    private final int userId;
    private final LocalDate receiptDate;
    private final List<BillLine> items;
    private final double total;

    public Receipt(long id, int userId, LocalDate receiptDate, List<BillLine> items, double total) {
        this.id = id;
        this.userId = userId;
        this.receiptDate = receiptDate;
        this.items = items;
        this.total = total;
    }

    public long getId() { return id; }
    public int getUserId() { return userId; }
    public LocalDate getReceiptDate() { return receiptDate; }
    public List<BillLine> getItems() { return items; }
    public double getTotal() { return total; }
}
