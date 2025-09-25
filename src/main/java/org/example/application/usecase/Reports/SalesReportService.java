
package org.example.application.usecase.Reports;

import org.example.application.ports.out.BillRepository;
import org.example.domain.model.Reports.SalesReportItem;

import java.util.List;

public class SalesReportService {
    private final BillRepository billRepo;

    public SalesReportService(BillRepository billRepo) {
        this.billRepo = billRepo;
    }

    public List<SalesReportItem> generateReport(String startDate, String endDate) {
        return billRepo.getSalesData(startDate, endDate);
    }
}
