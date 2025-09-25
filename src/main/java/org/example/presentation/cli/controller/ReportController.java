package org.example.presentation.cli.controller;

import org.example.application.ports.in.ReportUseCase;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;

import java.util.List;
import java.util.Scanner;

public class ReportController {
    private final ReportUseCase reportUseCase;

    // Constructor to initialize the report service
    public ReportController(ReportUseCase reportUseCase) {
        this.reportUseCase = reportUseCase;
    }

    // Method to display and manage the report options in CLI
    public void run() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1) Daily Sales Report");
            System.out.println("2) Revenue Report");
            System.out.println("3) Stock Movement Report");
            System.out.println("4) Stock By Batch Report");
            System.out.println("5) Reorder Report");
            System.out.println("0) Back");
            System.out.print("Choose an option: ");
            String option = sc.nextLine().trim();

            switch (option) {
                case "1" -> generateSalesReport();
                case "2" -> generateRevenueReport();
                case "3" -> generateStockMovementReport();
                case "4" -> generateStockByBatchReport();
                case "5" -> generateReorderReport();
                case "0" -> { return; }
                default -> System.out.println("Invalid option! Please try again.");
            }
        }
    }

    // Generate and display Sales Report
    private void generateSalesReport() {
        try {
            List<SalesReportItem> items = reportUseCase.getSalesReportData();
            System.out.println("\n=== Daily Sales Report ===");

            if (items.isEmpty()) {
                System.out.println("No sales data available for today.");
                return;
            }

            System.out.println("Item Code       | Qty Sold | Revenue");
            System.out.println("----------------+----------+-----------");
            double totalRevenue = 0.0;

            for (SalesReportItem item : items) {
                System.out.printf("%-15s | %8d | LKR %6.2f%n",
                    item.getItemCode(), item.getQuantitySold(), item.getRevenue());
                totalRevenue += item.getRevenue();
            }

            System.out.println("----------------+----------+-----------");
            System.out.printf("TOTAL REVENUE:                 LKR %6.2f%n", totalRevenue);

        } catch (Exception e) {
            System.out.println("⚠ Error fetching sales data: " + e.getMessage());
        }
    }

    // Generate and display Revenue Report
    private void generateRevenueReport() {
        try {
            List<RevenueReportItem> items = reportUseCase.getRevenueReportData();
            System.out.println("\n=== Revenue Report ===");

            if (items.isEmpty()) {
                System.out.println("No revenue data available.");
                return;
            }

            System.out.println("Item Code       | Revenue");
            System.out.println("----------------+-----------");
            double totalRevenue = 0.0;

            for (RevenueReportItem item : items) {
                System.out.printf("%-15s | LKR %6.2f%n", item.getItemCode(), item.getRevenue());
                totalRevenue += item.getRevenue();
            }

            System.out.println("----------------+-----------");
            System.out.printf("TOTAL REVENUE:    LKR %6.2f%n", totalRevenue);

        } catch (Exception e) {
            System.out.println("⚠ Error fetching revenue data: " + e.getMessage());
        }
    }

    // Generate and display Stock Movement Report
    private void generateStockMovementReport() {
        try {
            List<StockMovementReportItem> items = reportUseCase.getStockMovementReportData();
            System.out.println("\n=== Stock Movement Report ===");

            if (items.isEmpty()) {
                System.out.println("No stock movement data available.");
                return;
            }

            System.out.println("Item Code       | Qty Moved");
            System.out.println("----------------+----------");
            int totalMoved = 0;

            for (StockMovementReportItem item : items) {
                System.out.printf("%-15s | %8d%n", item.getItemCode(), item.getQuantityMoved());
                totalMoved += item.getQuantityMoved();
            }

            System.out.println("----------------+----------");
            System.out.printf("TOTAL MOVED:      %8d%n", totalMoved);

        } catch (Exception e) {
            System.out.println("⚠ Error fetching stock movement data: " + e.getMessage());
        }
    }

    // Generate and display Stock By Batch Report
    private void generateStockByBatchReport() {
        try {
            List<StockByBatchReportItem> items = reportUseCase.getStockByBatchReportData();
            System.out.println("\n=== Stock By Batch Report ===");

            if (items.isEmpty()) {
                System.out.println("No batch stock data available.");
                return;
            }

            System.out.println("Batch ID | Item Code       | Quantity");
            System.out.println("---------+----------------+----------");
            int totalQuantity = 0;

            for (StockByBatchReportItem item : items) {
                System.out.printf("%-8s | %-15s | %8d%n",
                    item.getBatchId(), item.getItemCode(), item.getQuantity());
                totalQuantity += item.getQuantity();
            }

            System.out.println("---------+----------------+----------");
            System.out.printf("TOTAL QUANTITY:             %8d%n", totalQuantity);

        } catch (Exception e) {
            System.out.println("⚠ Error fetching stock by batch data: " + e.getMessage());
        }
    }

    // Generate and display Reorder Report
    private void generateReorderReport() {
        try {
            List<StockItem> items = reportUseCase.getReorderReportData();
            System.out.println("\n=== Reorder Report (Items Below Restock Level) ===");

            if (items.isEmpty()) {
                System.out.println("✓ All items are adequately stocked. No reorders needed.");
                return;
            }

            System.out.println("Item Code       | Name                    | Shelf | Website | Main Store");
            System.out.println("----------------+-------------------------+-------+---------+-----------");

            for (StockItem item : items) {
                System.out.printf("%-15s | %-23s | %5d | %7d | %9d%n",
                    item.getItemCode(),
                    item.getName().length() > 23 ? item.getName().substring(0, 20) + "..." : item.getName(),
                    item.getQtyShelf(),
                    item.getQtyStore(),
                    item.getQtyMain());
            }

            System.out.println("\n⚠ " + items.size() + " item(s) need reordering!");

        } catch (Exception e) {
            System.out.println("⚠ Error fetching reorder data: " + e.getMessage());
        }
    }
}
