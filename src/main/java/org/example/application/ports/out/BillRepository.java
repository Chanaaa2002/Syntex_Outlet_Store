package org.example.application.ports.out;

import org.example.domain.model.Bill;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.RevenueReportItem;
import java.util.Optional;
import java.util.List;

public interface BillRepository {
    Bill save(Bill bill);
    Optional<Bill> findById(Long id);
    List<Bill> findByUserId(int userId);
    List<Bill> findAll();
    void deleteById(Long id);

    // Method used by SalesReportService
    List<SalesReportItem> getSalesData(String startDate, String endDate);

    // Method used by RevenueReportService
    List<RevenueReportItem> getRevenueData(String startDate, String endDate);
}
