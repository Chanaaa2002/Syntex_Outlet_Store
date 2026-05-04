package org.example.presentation.cli.controller;

import org.example.application.ports.in.ReportUseCase;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.domain.model.Reports.StockItem;
import org.example.domain.model.Reports.StockMovementReportItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ReportControllerTest {

    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @AfterEach
    void restoreSystemStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void shouldShowReportMenuAndExit() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        String output = runController("0\n", reportUseCase);

        assertThat(output).contains("--- Reports ---");
        assertThat(output).contains("Daily Sales Report");
        assertThat(output).contains("Revenue Report");
        assertThat(output).contains("Stock Movement Report");
        assertThat(output).contains("Reorder Report");
    }

    @Test
    void shouldShowInvalidOptionMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        String output = runController("99\n0\n", reportUseCase);

        assertThat(output).contains("Invalid option! Please try again.");
    }

    @Test
    void shouldGenerateSalesReportWithData() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getSalesReportData()).thenReturn(List.of(
                new SalesReportItem("APPLE001", 5, 600.00),
                new SalesReportItem("MILK001", 2, 500.00)
        ));

        String output = runController("1\n0\n", reportUseCase);

        verify(reportUseCase).getSalesReportData();

        assertThat(output).contains("=== Daily Sales Report ===");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("TOTAL REVENUE");
    }

    @Test
    void shouldShowEmptySalesReportMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getSalesReportData()).thenReturn(List.of());

        String output = runController("1\n0\n", reportUseCase);

        assertThat(output).contains("No sales data available for today.");
    }

    @Test
    void shouldHandleSalesReportError() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getSalesReportData())
                .thenThrow(new RuntimeException("sales db error"));

        String output = runController("1\n0\n", reportUseCase);

        assertThat(output).contains("⚠ Error fetching sales data: sales db error");
    }

    @Test
    void shouldGenerateRevenueReportWithData() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getRevenueReportData()).thenReturn(List.of(
                new RevenueReportItem("APPLE001", 600.00),
                new RevenueReportItem("MILK001", 500.00)
        ));

        String output = runController("2\n0\n", reportUseCase);

        verify(reportUseCase).getRevenueReportData();

        assertThat(output).contains("=== Revenue Report ===");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("TOTAL REVENUE");
    }

    @Test
    void shouldShowEmptyRevenueReportMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getRevenueReportData()).thenReturn(List.of());

        String output = runController("2\n0\n", reportUseCase);

        assertThat(output).contains("No revenue data available.");
    }

    @Test
    void shouldHandleRevenueReportError() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getRevenueReportData())
                .thenThrow(new RuntimeException("revenue db error"));

        String output = runController("2\n0\n", reportUseCase);

        assertThat(output).contains("⚠ Error fetching revenue data: revenue db error");
    }

    @Test
    void shouldGenerateStockMovementReportWithData() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockMovementReportData()).thenReturn(List.of(
                new StockMovementReportItem("APPLE001", "MAIN_STORE", "SHELF", 20, "2026-05-04"),
                new StockMovementReportItem("MILK001", "MAIN_STORE", "WEBSITE", 10, "2026-05-04")
        ));

        String output = runController("3\n0\n", reportUseCase);

        verify(reportUseCase).getStockMovementReportData();

        assertThat(output).contains("=== Stock Movement Report ===");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("TOTAL MOVED");
    }

    @Test
    void shouldShowEmptyStockMovementReportMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockMovementReportData()).thenReturn(List.of());

        String output = runController("3\n0\n", reportUseCase);

        assertThat(output).contains("No stock movement data available.");
    }

    @Test
    void shouldHandleStockMovementReportError() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockMovementReportData())
                .thenThrow(new RuntimeException("movement db error"));

        String output = runController("3\n0\n", reportUseCase);

        assertThat(output).contains("⚠ Error fetching stock movement data: movement db error");
    }

    @Test
    void shouldGenerateStockByBatchReportWithData() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockByBatchReportData()).thenReturn(List.of(
                new StockByBatchReportItem("APPLE001", "7", 80),
                new StockByBatchReportItem("MILK001", "8", 40)
        ));

        String output = runController("4\n0\n", reportUseCase);

        verify(reportUseCase).getStockByBatchReportData();

        assertThat(output).contains("=== Stock By Batch Report ===");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("TOTAL QUANTITY");
    }

    @Test
    void shouldShowEmptyStockByBatchReportMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockByBatchReportData()).thenReturn(List.of());

        String output = runController("4\n0\n", reportUseCase);

        assertThat(output).contains("No batch stock data available.");
    }

    @Test
    void shouldHandleStockByBatchReportError() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getStockByBatchReportData())
                .thenThrow(new RuntimeException("batch db error"));

        String output = runController("4\n0\n", reportUseCase);

        assertThat(output).contains("⚠ Error fetching stock by batch data: batch db error");
    }

    @Test
    void shouldGenerateReorderReportWithData() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getReorderReportData()).thenReturn(List.of(
                new StockItem("APPLE001", "Red Apple", 2, 1, 3),
                new StockItem("MILK001", "Fresh Milk Long Name Product", 1, 0, 2)
        ));

        String output = runController("5\n0\n", reportUseCase);

        verify(reportUseCase).getReorderReportData();

        assertThat(output).contains("=== Reorder Report");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("item(s) need reordering");
    }

    @Test
    void shouldShowEmptyReorderReportMessage() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getReorderReportData()).thenReturn(List.of());

        String output = runController("5\n0\n", reportUseCase);

        assertThat(output).contains("All items are adequately stocked");
    }

    @Test
    void shouldHandleReorderReportError() {
        ReportUseCase reportUseCase = mock(ReportUseCase.class);

        when(reportUseCase.getReorderReportData())
                .thenThrow(new RuntimeException("reorder db error"));

        String output = runController("5\n0\n", reportUseCase);

        assertThat(output).contains("⚠ Error fetching reorder data: reorder db error");
    }

    private String runController(String input, ReportUseCase reportUseCase) {
        ByteArrayInputStream testInput = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        System.setIn(testInput);
        System.setOut(new PrintStream(testOutput));

        ReportController controller = new ReportController(reportUseCase);
        controller.run();

        return testOutput.toString();
    }
}