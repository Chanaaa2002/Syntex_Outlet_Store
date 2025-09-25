package org.example.domain.model;

import java.time.LocalDate;
import java.util.List;

public class Bill {
    private final long id;
    private final int userId;
    private final LocalDate billDate;
    private final List<BillLine> lines;
    private final double total;

    public Bill(long id, int userId, LocalDate billDate, List<BillLine> lines, double total) {
        this.id = id;
        this.userId = userId;
        this.billDate = billDate;
        this.lines = lines;
        this.total = total;
    }

    public long getId() { return id; }
    public int getUserId() { return userId; }
    public LocalDate getBillDate() { return billDate; }
    public List<BillLine> getLines() { return lines; }
    public double getTotal() { return total; }
}
