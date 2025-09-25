package org.example.application.ports.in;

import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.model.Reports.StockItem;

import java.util.List;

public interface ReportUseCase {
    List<SalesReportItem> getSalesReportData();
    List<RevenueReportItem> getRevenueReportData();
    List<StockMovementReportItem> getStockMovementReportData();
    List<StockByBatchReportItem> getStockByBatchReportData();
    List<StockItem> getReorderReportData();
}
