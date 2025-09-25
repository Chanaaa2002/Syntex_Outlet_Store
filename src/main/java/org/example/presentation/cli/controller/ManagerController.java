package org.example.presentation.cli.controller;

import org.example.application.ports.in.BatchUseCase;
import org.example.application.ports.in.DiscountUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.in.MoveStockUseCase;
import org.example.application.ports.in.ReportUseCase;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Item;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ManagerController {

    private final ItemUseCase items;
    private final BatchUseCase batches;
    private final MoveStockUseCase mover;
    private final DiscountUseCase discounts;
    private final ReportUseCase reportUseCase;

    public ManagerController(ItemUseCase items,
                             BatchUseCase batches,
                             MoveStockUseCase mover,
                             DiscountUseCase discounts,
                             ReportUseCase reportUseCase){
        this.items = items;
        this.batches = batches;
        this.mover = mover;
        this.discounts = discounts;
        this.reportUseCase = reportUseCase;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("""
                ============================
                  MANAGER - STOCK MANAGEMENT
                ============================
                1) Item Menu
                2) Add batch
                3) Edit batch
                4) Delete batch
                5) List batches by item
                6) Move to SHELF
                7) Move to WEBSITE
                8) Set batch discount
                9) View Reports
                0) Back
                """);
            System.out.print("Select: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> itemsMenu(sc);
                    case "2" -> addBatch(sc);
                    case "3" -> editBatch(sc);
                    case "4" -> deleteBatch(sc);
                    case "5" -> listBatches(sc);
                    case "6" -> move(sc, StockLocation.SHELF);
                    case "7" -> move(sc, StockLocation.WEBSITE);
                    case "8" -> setDiscount(sc);
                    case "9" -> viewReports(sc);
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void viewReports(Scanner sc) {
        // Instantiate and run the ReportController when the user selects "View Reports"
        ReportController reportController = new ReportController(reportUseCase);
        reportController.run();
    }

    // ---------- ITEMS (CRUD) ----------

    private void itemsMenu(Scanner sc) {
        while (true) {
            System.out.println("""
                [ITEMS]
                1) Add
                2) Edit
                3) Delete
                4) List
                0) Back
                """);
            System.out.print("Select: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> addItem(sc);
                    case "2" -> editItem(sc);
                    case "3" -> deleteItem(sc);
                    case "4" -> listItems();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
    }

    private void addItem(Scanner sc) {
        String code = ask(sc, "Code");
        String name = ask(sc, "Name");
        double price = readDouble(sc, "Price");
        int restock = readInt(sc, "Restock level");
        items.addItem(code, name, price, restock);
        System.out.println("✓ Item added");
    }

    private void editItem(Scanner sc) {
        String code = ask(sc, "Code");
        String name = ask(sc, "New name");
        double price = readDouble(sc, "New price");
        int restock = readInt(sc, "New restock level");
        items.updateItem(code, name, price, restock);
        System.out.println("✓ Item updated");
    }

    private void deleteItem(Scanner sc) {
        String code = ask(sc, "Code");
        items.deleteItem(code);
        System.out.println("✓ Item deleted");
    }

    private void listItems() {
        System.out.println("Enter item code to search (or press Enter to skip):");
        // Since we don't have a list method, we'll just show a message
        System.out.println("Please enter an item code to search for a specific item.");
        System.out.println("(List all functionality not implemented - need to add getAllItems() to ItemUseCase)");
    }

    // ---------- BATCHES ----------

    private void addBatch(Scanner sc) {
        String code = ask(sc, "Item code");
        // Check if item exists by trying to find it
        try {
            items.findByCode(code);
        } catch (Exception e) {
            System.out.println("Item does not exist. Add the item first (Menu → Items).");
            return;
        }
        LocalDate purchased = readDate(sc, "Purchased on (yyyy-mm-dd)");
        int qty = readInt(sc, "Qty");
        LocalDate exp = readDateOrBlank(sc, "Expires on (yyyy-mm-dd or blank)");
        Batch batch = batches.addBatch(code, purchased, qty, exp);
        System.out.println("✓ Batch added id=" + batch.getId());
    }

    private void editBatch(Scanner sc) {
        long id = readLong(sc, "Batch id");
        int newQty = readInt(sc, "New quantity available");
        batches.updateBatchQuantity(id, newQty);
        System.out.println("✓ Batch updated");
    }

    private void deleteBatch(Scanner sc) {
        long id = readLong(sc, "Batch id");
        // Note: The current BatchUseCase doesn't have a remove method
        // You may need to add this method to the interface
        System.out.println("Delete batch functionality not implemented in BatchUseCase interface");
    }

    private void listBatches(Scanner sc) {
        String code = ask(sc, "Item code");
        List<Batch> list = batches.findByItemCode(code);
        if (list.isEmpty()) {
            System.out.println("(no active batches)");
            return;
        }
        list.forEach(b -> System.out.printf("#%d %s qty:%d exp:%s%n",
                b.getId(), b.getPurchasedOn(), b.getQtyAvailable(), b.getExpiresOn()));
    }

    // ---------- MOVE STOCK ----------

    private void move(Scanner sc, StockLocation dest) {
        String code = ask(sc, "Item code");
        int qty = readInt(sc, "Qty to move to " + dest);
        mover.move(code, qty, dest); // FEFO happens inside the use case
        System.out.println("✓ Moved " + qty + " of " + code + " to " + dest);
    }

    // ---------- DISCOUNT ----------

    private void setDiscount(Scanner sc) {
        long id = readLong(sc, "Batch id");
        double pct = readDouble(sc, "Discount % (0..100)");
        discounts.setForBatch(id, pct);
        System.out.println("✓ Discount set");
    }

    // ---------- Helpers ----------

    private String ask(Scanner sc, String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    private int readInt(Scanner sc, String label) {
        System.out.print(label + ": ");
        return Integer.parseInt(sc.nextLine().trim());
    }

    private long readLong(Scanner sc, String label) {
        System.out.print(label + ": ");
        return Long.parseLong(sc.nextLine().trim());
    }

    private double readDouble(Scanner sc, String label) {
        System.out.print(label + ": ");
        return Double.parseDouble(sc.nextLine().trim());
    }

    private LocalDate readDate(Scanner sc, String label) {
        System.out.print(label + ": ");
        return LocalDate.parse(sc.nextLine().trim());
    }

    private LocalDate readDateOrBlank(Scanner sc, String label) {
        System.out.print(label + ": ");
        String input = sc.nextLine().trim();
        return input.isEmpty() ? null : LocalDate.parse(input);
    }
}
