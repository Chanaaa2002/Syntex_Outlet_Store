package org.example.presentation.cli.controller;

import org.example.application.ports.in.BatchUseCase;
import org.example.application.ports.in.DiscountUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.in.MoveStockUseCase;
import org.example.application.ports.in.ReportUseCase;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Batch;
import org.example.domain.model.Item;
import org.example.infrastructure.config.Wiring;
import org.example.infrastructure.DatabaseBatchRepository;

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
                System.out.println("Error: " + e.getMessage());
                if (e.getCause() != null) System.out.println("Cause: " + e.getCause().getMessage());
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
                System.out.println("Error: " + e.getMessage());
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
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter item code to search (or press Enter to skip): ");
        String code = sc.nextLine().trim();
        if (code.isEmpty()) {
            List<Item> allItems = items.getAllItems();
            if (allItems.isEmpty()) {
                System.out.println("No items found.");
            } else {
                System.out.println("All items:");
                for (Item item : allItems) {
                    System.out.printf("Code: %s, Name: %s, Price: %.2f, Restock level: %d\n",
                        item.getCode(), item.getName(), item.getPrice(), item.getRestockLevel());
                }
            }
        } else {
            try {
                Item item = items.findByCode(code);
                System.out.printf("Code: %s, Name: %s, Price: %.2f, Restock level: %d\n",
                    item.getCode(), item.getName(), item.getPrice(), item.getRestockLevel());
            } catch (Exception e) {
                System.out.println("Item not found: " + code);
            }
        }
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
        System.out.print("Batch id or item code: ");
        String input = sc.nextLine().trim();
        long id;
        try {
            // try numeric id first
            id = Long.parseLong(input);
        } catch (NumberFormatException nfe) {
            // treat as item code
            String code = input.toUpperCase();
            List<Batch> list = batches.findByItemCode(code);
            if (list.isEmpty()) {
                System.out.println("No batches found for item: " + code);
                return;
            }
            if (list.size() == 1) {
                id = list.get(0).getId();
                System.out.println("Found single batch #" + id + " for item " + code);
            } else {
                System.out.println("Multiple batches found for " + code + ":");
                for (Batch b : list) {
                    System.out.printf("#%d | QTY_AVAILABLE=%d | PURCHASED=%s | EXPIRES=%s\n", b.getId(), b.getQtyAvailable(), b.getPurchasedOn(), b.getExpiresOn());
                }
                id = readLong(sc, "Batch id to edit");
            }
        }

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
        // Prompt for item code; if blank, list all batches, otherwise list batches for that item
        System.out.print("Enter item code to filter (or press Enter to list all batches): ");
        String code = sc.nextLine().trim();
        List<Batch> list;
        if (code.isEmpty()) {
            list = batches.findAll();
        } else {
            try {
                // Ensure item exists, then fetch batches for that item
                items.findByCode(code);
                list = batches.findByItemCode(code);
            } catch (Exception e) {
                System.out.println("Item not found: " + code);
                return;
            }
        }

        if (list.isEmpty()) {
            System.out.println("(no batches)");
            return;
        }
        System.out.println("ID | ITEM | PURCHASED | QTY_INIT | QTY_AVAILABLE | EXPIRES");
        list.forEach(b -> System.out.printf("#%d | %s | %s | %d | %d | %s%n",
                b.getId(), b.getItemCode(), b.getPurchasedOn(), b.getQtyInitial(), b.getQtyAvailable(), b.getExpiresOn()));
    }

    // ---------- MOVE STOCK ----------

    private void move(Scanner sc, StockLocation dest) {
        String code = ask(sc, "Item code");
        int qty = readInt(sc, "Qty to move to " + dest);
        mover.move(code, qty, dest);
        System.out.println("✓ Moved " + qty + " of " + code + " to " + dest);
    }

    // ---------- DISCOUNT ----------

    private void setDiscount(Scanner sc) {
        List<Batch> list = batches.findAll();

        if (list.isEmpty()) {
            System.out.println("No batches available. Please add a batch first.");
            return;
        }

        System.out.println("\nAvailable Batches:");
        System.out.println("----------------------------------------------------------------");
        System.out.printf("%-10s %-15s %-15s %-15s%n",
                "Batch ID", "Item Code", "Available Qty", "Expires On");
        System.out.println("----------------------------------------------------------------");

        list.forEach(batch -> System.out.printf("%-10d %-15s %-15d %-15s%n",
                batch.getId(),
                batch.getItemCode(),
                batch.getQtyAvailable(),
                batch.getExpiresOn()));

        System.out.println("----------------------------------------------------------------");

        long id = readLong(sc, "Enter Batch ID from the above list");
        double pct = readDouble(sc, "Discount % (0..100)");

        discounts.setForBatch(id, pct);
        System.out.println("✓ Discount set for batch #" + id);
    }

    // ---------- Helpers ----------

    private String ask(Scanner sc, String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim().toUpperCase();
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

    private void dbCheck(Scanner sc) {
        try {
            System.out.print("Enter item code to inspect (or blank for all): ");
            String code = sc.nextLine().trim();

            // If we can access the concrete repository, call its diagnostic helper
            try {
                org.example.application.ports.out.BatchRepository repo = Wiring.getInstance().getBatchRepository();
                if (repo instanceof DatabaseBatchRepository dbr) {
                    String diag = dbr.diagnostic(code.isEmpty() ? null : code);
                    System.out.println(diag);
                    return;
                }
            } catch (Exception ex) {
                // ignore and fall back
            }

            // Fallback: list batches via the usecase
            List<Batch> all = batches.findAll();
            System.out.println("DB OK: found " + all.size() + " batches (showing first 10)");
            int i = 0;
            for (Batch b : all) {
                System.out.printf("#%d | %s | QTY_AVAILABLE=%d\n", b.getId(), b.getItemCode(), b.getQtyAvailable());
                if (++i >= 10) break;
            }
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
            if (e.getCause() != null) System.out.println("Cause: " + e.getCause().getMessage());
            e.printStackTrace(System.out);
        }
    }
}
