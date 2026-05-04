package org.example.presentation.cli.controller;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.example.domain.model.Receipt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Scanner;

public class CashierController {
    private final CartUseCase cart;
    private final CheckoutUseCase checkout;
    private final ItemUseCase items;
    private final String cashier;
    private final int cashierUserId;

    public CashierController(CartUseCase cart,
                             CheckoutUseCase checkout,
                             ItemUseCase items,
                             String cashierUsername,
                             int cashierUserId) {
        this.cart = cart;
        this.checkout = checkout;
        this.items = items;
        this.cashier = cashierUsername;
        this.cashierUserId = cashierUserId;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("""
                [CASHIER]
                1) Add item to cart
                2) Remove item from cart
                3) View cart
                4) Checkout (cash)
                0) Back
                """);

            System.out.print("Select: ");
            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1" -> add(sc);
                    case "2" -> remove(sc);
                    case "3" -> view();
                    case "4" -> pay(sc);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
    }

    private void add(Scanner sc) {
        while (true) {
            System.out.println("\nEnter item code to add:");
            System.out.print("Item code: ");
            String code = sc.nextLine().trim().toUpperCase();

            if (code.isEmpty()) {
                System.out.println("Item code cannot be empty.");
            } else {
                try {
                    Item item = items.findByCode(code);

                    System.out.printf("Found: %s - %s (LKR %.2f)%n",
                            item.getCode(), item.getName(), item.getPrice());

                    System.out.print("Qty: ");
                    int qty = Integer.parseInt(sc.nextLine().trim());

                    if (qty <= 0) {
                        System.out.println("Quantity must be greater than 0.");
                    } else {
                        cart.add(code, qty);
                        System.out.println("✓ Added to cart");
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity. Please enter a valid number.");
                } catch (Exception e) {
                    System.out.println("Item not found or error: " + e.getMessage());
                }
            }

            System.out.print("Add another item? (y/n): ");
            String again = sc.nextLine().trim();

            if (!again.equalsIgnoreCase("y")) {
                break;
            }
        }
    }

    private void remove(Scanner sc) {
        System.out.print("Item code: ");
        cart.remove(sc.nextLine().trim().toUpperCase());
        System.out.println("✓ Removed");
    }

    private void view() {
        List<CartItem> list = cart.items();

        if (list.isEmpty()) {
            System.out.println("(empty)");
            return;
        }

        double sub = 0;
        double disc = 0;
        double total = 0;

        System.out.println("CODE | NAME | UNIT PRICE | QTY | DISC% | DISC AMT | LINE TOTAL");

        for (CartItem ci : list) {
            System.out.printf("%s | %s | LKR %,.2f | %d | %.2f | LKR %,.2f | LKR %,.2f%n",
                    ci.getCode(),
                    ci.getName(),
                    ci.getUnitPrice(),
                    ci.getQty(),
                    ci.getDiscPct(),
                    ci.getDiscAmt(),
                    ci.getLineTotal());

            sub += ci.getUnitPrice() * ci.getQty();
            disc += ci.getDiscAmt();
            total += ci.getLineTotal();
        }

        System.out.printf("Subtotal: LKR %,.2f  Discount: LKR %,.2f  Total: LKR %,.2f%n",
                sub, disc, total);
    }

    private void pay(Scanner sc) {
        List<CartItem> cartItems = cart.items();

        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.print("Cash given: ");
        double cash = Double.parseDouble(sc.nextLine().trim());

        Receipt r = checkout.checkout(cashierUserId, cartItems);

        System.out.println("\n===== RECEIPT =====");
        System.out.println("Receipt ID: " + r.getId());
        System.out.println("Date: " + r.getReceiptDate());

        double subtotal = 0;
        double totalDiscount = 0;

        for (var item : r.getItems()) {
            double lineTotal = item.getUnitPrice() * item.getQty();
            double discountAmt = lineTotal * (item.getDiscountPct() / 100);
            double finalLineTotal = lineTotal - discountAmt;

            System.out.printf("%s - %s x%d @ LKR %,.2f (-%.2f%%) => LKR %,.2f%n",
                    item.getCode(),
                    item.getName(),
                    item.getQty(),
                    item.getUnitPrice(),
                    item.getDiscountPct(),
                    finalLineTotal);

            subtotal += lineTotal;
            totalDiscount += discountAmt;
        }

        System.out.printf("Subtotal: LKR %,.2f%nDiscount: LKR %,.2f%nTotal: LKR %,.2f%n",
                subtotal, totalDiscount, r.getTotal());

        System.out.printf("Cash: LKR %,.2f  Change: LKR %,.2f%n",
                cash, cash - r.getTotal());

        System.out.println("===================\n");

        saveReceiptToTextFile(r, cash);
    }

    private void saveReceiptToTextFile(Receipt r, double cash) {
        try {
            Path folder = Path.of("src", "main", "resources", "bills", "instore");

            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
            }

            Path file = folder.resolve("receipt_" + r.getId() + ".txt");

            StringBuilder sb = new StringBuilder();

            sb.append("===== SYOS IN-STORE RECEIPT =====\n");
            sb.append("Receipt ID: ").append(r.getId()).append("\n");
            sb.append("Date: ").append(r.getReceiptDate()).append("\n");
            sb.append("Cashier: ").append(cashier).append("\n");
            sb.append("---------------------------------\n");

            double subtotal = 0;
            double totalDiscount = 0;

            for (var item : r.getItems()) {
                double grossLineTotal = item.getUnitPrice() * item.getQty();
                double discountAmount = grossLineTotal * (item.getDiscountPct() / 100);
                double finalLineTotal = grossLineTotal - discountAmount;

                sb.append(item.getCode())
                        .append(" - ")
                        .append(item.getName())
                        .append(" x")
                        .append(item.getQty())
                        .append(" @ LKR ")
                        .append(String.format("%,.2f", item.getUnitPrice()))
                        .append(" (-")
                        .append(String.format("%.2f", item.getDiscountPct()))
                        .append("%) => LKR ")
                        .append(String.format("%,.2f", finalLineTotal))
                        .append("\n");

                subtotal += grossLineTotal;
                totalDiscount += discountAmount;
            }

            sb.append("---------------------------------\n");
            sb.append("Subtotal: LKR ").append(String.format("%,.2f", subtotal)).append("\n");
            sb.append("Discount: LKR ").append(String.format("%,.2f", totalDiscount)).append("\n");
            sb.append("Total: LKR ").append(String.format("%,.2f", r.getTotal())).append("\n");
            sb.append("Cash: LKR ").append(String.format("%,.2f", cash)).append("\n");
            sb.append("Change: LKR ").append(String.format("%,.2f", cash - r.getTotal())).append("\n");
            sb.append("=================================\n");

            Files.writeString(
                    file,
                    sb.toString(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            System.out.println("✓ Receipt saved to file: " + file);

        } catch (IOException e) {
            System.out.println("⚠ Receipt printed, but failed to save text file: " + e.getMessage());
        }
    }
}