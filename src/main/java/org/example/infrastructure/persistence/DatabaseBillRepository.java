package org.example.infrastructure.persistence;

import org.example.application.ports.out.BillRepository;
import org.example.domain.model.Bill;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.infrastructure.config.Database;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DatabaseBillRepository implements BillRepository {
    private final Database database;
    // In-memory storage for demonstration (replace with actual database operations)
    private final Map<Long, Bill> bills = new ConcurrentHashMap<>();

    public DatabaseBillRepository(Database database) {
        this.database = database;
    }

    @Override
    public Bill save(Bill bill) {
        bills.put(bill.getId(), bill);
        return bill;
    }

    @Override
    public Optional<Bill> findById(Long id) {
        return Optional.ofNullable(bills.get(id));
    }

    @Override
    public List<Bill> findByUserId(int userId) {
        return bills.values().stream()
                .filter(bill -> bill.getUserId() == userId)
                .toList();
    }

    @Override
    public List<Bill> findAll() {
        return new ArrayList<>(bills.values());
    }

    @Override
    public void deleteById(Long id) {
        bills.remove(id);
    }

    @Override
    public List<SalesReportItem> getSalesData(String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);

        // For demonstration - in real implementation, query the database
        List<SalesReportItem> salesData = new ArrayList<>();

        bills.values().stream()
                .filter(bill -> !bill.getBillDate().isBefore(start) && !bill.getBillDate().isAfter(end))
                .forEach(bill -> {
                    // Convert bill data to sales report items
                    // This is a simplified implementation
                    bill.getLines().forEach(line -> {
                        double totalSales = line.getUnitPrice() * line.getQty() * (1 - line.getDiscountPct() / 100);
                        SalesReportItem item = new SalesReportItem(
                                line.getCode(),     // itemCode
                                line.getQty(),      // quantitySold
                                totalSales          // totalSales
                        );
                        salesData.add(item);
                    });
                });

        return salesData;
    }

    @Override
    public List<RevenueReportItem> getRevenueData(String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);

        // Calculate revenue by item for the date range
        Map<String, Double> revenueByItem = new ConcurrentHashMap<>();

        bills.values().stream()
                .filter(bill -> !bill.getBillDate().isBefore(start) && !bill.getBillDate().isAfter(end))
                .forEach(bill -> bill.getLines().forEach(line -> {
                    String itemCode = line.getCode();  // Changed from getItemCode()
                    double lineRevenue = line.getUnitPrice() * line.getQty() * (1 - line.getDiscountPct() / 100);
                    revenueByItem.merge(itemCode, lineRevenue, Double::sum);
                }));

        return revenueByItem.entrySet().stream()
                .map(entry -> new RevenueReportItem(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
