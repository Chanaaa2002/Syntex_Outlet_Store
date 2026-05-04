package org.example.presentation.cli.controller;

import org.example.application.ports.in.BatchUseCase;
import org.example.application.ports.in.DiscountUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.in.MoveStockUseCase;
import org.example.application.ports.in.ReportUseCase;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Item;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ManagerControllerTest {

    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @AfterEach
    void restoreSystemStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void shouldShowManagerMenuAndExit() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String output = runController("0\n", items, batches, mover, discounts, reports);

        assertThat(output).contains("MANAGER - STOCK MANAGEMENT");
        assertThat(output).contains("Item Menu");
        assertThat(output).contains("Move to SHELF");
        assertThat(output).contains("Set batch discount");
    }

    @Test
    void shouldShowInvalidOptionMessage() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String output = runController("99\n0\n", items, batches, mover, discounts, reports);

        assertThat(output).contains("Invalid option");
    }

    @Test
    void shouldAddItemFromItemMenu() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                1
                1
                APPLE001
                Red Apple
                120.50
                50
                0
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).addItem("APPLE001", "RED APPLE", 120.50, 50);
        assertThat(output).contains("✓ Item added");
    }

    @Test
    void shouldEditItemFromItemMenu() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                1
                2
                APPLE001
                Green Apple
                140.00
                60
                0
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).updateItem("APPLE001", "GREEN APPLE", 140.00, 60);
        assertThat(output).contains("✓ Item updated");
    }

    @Test
    void shouldDeleteItemFromItemMenu() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                1
                3
                APPLE001
                0
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).deleteItem("APPLE001");
        assertThat(output).contains("✓ Item deleted");
    }

    @Test
    void shouldRejectInvalidItemMenuOption() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                1
                99
                0
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        assertThat(output).contains("Invalid option");
    }

    @Test
    void shouldAddBatchWhenItemExists() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(items.findByCode("APPLE001"))
                .thenReturn(new Item("APPLE001", "Red Apple", 120.00, 50));

        Batch savedBatch = new Batch(
                7L,
                "APPLE001",
                LocalDate.of(2026, 5, 4),
                100,
                100,
                LocalDate.of(2026, 9, 23)
        );

        when(batches.addBatch(
                eq("APPLE001"),
                eq(LocalDate.of(2026, 5, 4)),
                eq(100),
                eq(LocalDate.of(2026, 9, 23))
        )).thenReturn(savedBatch);

        String input = """
                2
                APPLE001
                2026-05-04
                100
                2026-09-23
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).findByCode("APPLE001");
        verify(batches).addBatch(
                "APPLE001",
                LocalDate.of(2026, 5, 4),
                100,
                LocalDate.of(2026, 9, 23)
        );

        assertThat(output).contains("✓ Batch added id=7");
    }

    @Test
    void shouldNotAddBatchWhenItemDoesNotExist() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(items.findByCode("WRONG001"))
                .thenThrow(new RuntimeException("Item not found"));

        String input = """
                2
                WRONG001
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).findByCode("WRONG001");
        verify(batches, never()).addBatch(anyString(), any(), anyInt(), any());

        assertThat(output).contains("Item does not exist");
    }

    @Test
    void shouldEditBatchUsingNumericId() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                3
                7
                80
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).updateBatchQuantity(7L, 80);
        assertThat(output).contains("✓ Batch updated");
    }

    @Test
    void shouldEditBatchUsingItemCodeWhenSingleBatchExists() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        Batch batch = new Batch(
                9L,
                "APPLE001",
                LocalDate.of(2026, 5, 4),
                100,
                100,
                LocalDate.of(2026, 9, 23)
        );

        when(batches.findByItemCode("APPLE001")).thenReturn(List.of(batch));

        String input = """
                3
                APPLE001
                70
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).findByItemCode("APPLE001");
        verify(batches).updateBatchQuantity(9L, 70);

        assertThat(output).contains("Found single batch #9");
        assertThat(output).contains("✓ Batch updated");
    }

    @Test
    void shouldShowMessageWhenEditingBatchByItemCodeWithNoBatches() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(batches.findByItemCode("APPLE001")).thenReturn(List.of());

        String input = """
                3
                APPLE001
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).findByItemCode("APPLE001");
        verify(batches, never()).updateBatchQuantity(anyLong(), anyInt());

        assertThat(output).contains("No batches found for item: APPLE001");
    }

    @Test
    void shouldShowDeleteBatchNotImplementedMessage() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                4
                7
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        assertThat(output).contains("Delete batch functionality not implemented");
    }

    @Test
    void shouldListAllBatchesWhenCodeBlank() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(batches.findAll()).thenReturn(List.of(
                new Batch(7L, "APPLE001", LocalDate.of(2026, 5, 4), 100, 80, LocalDate.of(2026, 9, 23))
        ));

        String input = """
                5
                
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).findAll();
        assertThat(output).contains("ID | ITEM | PURCHASED");
        assertThat(output).contains("APPLE001");
    }

    @Test
    void shouldListBatchesByItemCode() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(items.findByCode("APPLE001"))
                .thenReturn(new Item("APPLE001", "Red Apple", 120.00, 50));

        when(batches.findByItemCode("APPLE001")).thenReturn(List.of(
                new Batch(7L, "APPLE001", LocalDate.of(2026, 5, 4), 100, 80, LocalDate.of(2026, 9, 23))
        ));

        String input = """
                5
                APPLE001
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(items).findByCode("APPLE001");
        verify(batches).findByItemCode("APPLE001");

        assertThat(output).contains("APPLE001");
        assertThat(output).contains("#7");
    }

    @Test
    void shouldMoveStockToShelf() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                6
                APPLE001
                20
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(mover).move("APPLE001", 20, StockLocation.SHELF);
        assertThat(output).contains("✓ Moved 20 of APPLE001 to SHELF");
    }

    @Test
    void shouldMoveStockToWebsite() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        String input = """
                7
                APPLE001
                15
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(mover).move("APPLE001", 15, StockLocation.WEBSITE);
        assertThat(output).contains("✓ Moved 15 of APPLE001 to WEBSITE");
    }

    @Test
    void shouldSetBatchDiscountWhenBatchesExist() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(batches.findAll()).thenReturn(List.of(
                new Batch(7L, "APPLE001", LocalDate.of(2026, 5, 4), 100, 80, LocalDate.of(2026, 9, 23))
        ));

        String input = """
                8
                7
                25
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).findAll();
        verify(discounts).setForBatch(7L, 25.0);

        assertThat(output).contains("Available Batches");
        assertThat(output).contains("✓ Discount set for batch #7");
    }

    @Test
    void shouldNotSetBatchDiscountWhenNoBatchesExist() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        when(batches.findAll()).thenReturn(List.of());

        String input = """
                8
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        verify(batches).findAll();
        verify(discounts, never()).setForBatch(anyLong(), anyDouble());

        assertThat(output).contains("No batches available");
    }

    @Test
    void shouldShowErrorWhenUseCaseThrowsException() {
        ItemUseCase items = mock(ItemUseCase.class);
        BatchUseCase batches = mock(BatchUseCase.class);
        MoveStockUseCase mover = mock(MoveStockUseCase.class);
        DiscountUseCase discounts = mock(DiscountUseCase.class);
        ReportUseCase reports = mock(ReportUseCase.class);

        doThrow(new RuntimeException("Insufficient stock"))
                .when(mover).move("APPLE001", 999, StockLocation.SHELF);

        String input = """
                6
                APPLE001
                999
                0
                """;

        String output = runController(input, items, batches, mover, discounts, reports);

        assertThat(output).contains("Error: Insufficient stock");
    }

    private String runController(String input,
                                 ItemUseCase items,
                                 BatchUseCase batches,
                                 MoveStockUseCase mover,
                                 DiscountUseCase discounts,
                                 ReportUseCase reports) {

        ByteArrayInputStream testInput = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        System.setIn(testInput);
        System.setOut(new PrintStream(testOutput));

        ManagerController controller = new ManagerController(
                items,
                batches,
                mover,
                discounts,
                reports
        );

        controller.run();

        return testOutput.toString();
    }
}