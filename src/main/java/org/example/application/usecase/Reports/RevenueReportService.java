package org.example.application.usecase.Reports;

import org.example.application.ports.out.BillRepository;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Bill;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class RevenueReportService {
    private final BillRepository billRepo;

    public RevenueReportService(BillRepository billRepo) {
        this.billRepo = billRepo;
    }

    public List<RevenueReportItem> generateReport(String startDate, String endDate) {
        // Workaround: Calculate revenue data directly from bills since getRevenueData isn't being recognized
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);

        // Get all bills and filter by date range
        List<Bill> allBills = billRepo.findAll();
        Map<String, Double> revenueByItem = new ConcurrentHashMap<>();

        allBills.stream()
                .filter(bill -> !bill.getBillDate().isBefore(start) && !bill.getBillDate().isAfter(end))
                .forEach(bill -> {
                    bill.getLines().forEach(line -> {
                        String itemCode = line.getCode();
                        double lineRevenue = line.getUnitPrice() * line.getQty() * (1 - line.getDiscountPct() / 100);
                        revenueByItem.merge(itemCode, lineRevenue, Double::sum);
                    });
                });

        return revenueByItem.entrySet().stream()
                .map(entry -> new RevenueReportItem(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}