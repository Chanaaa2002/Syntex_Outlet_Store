
package org.example.application.usecase.Reports;

import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Reports.StockByBatchReportItem;
import java.util.List;

public class StockByBatchReportService {
    private final BatchRepository batchRepo;

    public StockByBatchReportService(BatchRepository batchRepo) {
        this.batchRepo = batchRepo;
    }

    public List<StockByBatchReportItem> generateReport() {
        return batchRepo.getStockByBatch();
    }
}
