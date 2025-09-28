package org.example.presentation.cli.controller;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.example.domain.model.Receipt;

import java.util.List;
import java.util.Scanner;

public class OnlineController {
    private final CartUseCase cart;
    private final CheckoutUseCase checkout;
    private final ItemUseCase items;
    private final StockRepository stock;   // interface
    private final String customer;

    public OnlineController(CartUseCase cart,
                            CheckoutUseCase checkout,
                            ItemUseCase items,
                            StockRepository stock,
                            String customerUsername) {
        this.cart = cart;
        this.checkout = checkout;
        this.items = items;
        this.stock = stock;
        this.customer = customerUsername;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("""
                [ONLINE SHOP]
                1) Browse items
                2) Add to cart
                3) Edit cart (change qty / remove)
                4) View cart
                5) Checkout
                0) Back
                """);
            System.out.print("Select: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> browse();
                    case "2" -> add(sc);
                    case "3" -> edit(sc);
                    case "4" -> viewCart();
                    case "5" -> checkout(sc);
                    case "0" -> { return; }
                    default -> System.out.println("Invalid");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
    }

    private void browse() {
        List<Item> all = items.getAllItems();
        if (all == null || all.isEmpty()) {
            System.out.println("No items available.");
            return;
        }
        System.out.println("CODE | NAME | PRICE | WEBSITE_STOCK");
        for (Item it : all) {
            int websiteStock = stock.getQty(it.getCode(), StockLocation.WEBSITE);
            System.out.printf("%s | %s | LKR %.2f | %d%n",
                    it.getCode(), it.getName(), it.getPrice(), websiteStock);
        }
    }

    private void add(Scanner sc) {
        System.out.print("Enter item code: ");
        String code = sc.nextLine().trim().toUpperCase();

        try {
            Item item = items.findByCode(code);
            int websiteStock = stock.getQty(code, StockLocation.WEBSITE);
            System.out.printf("Found: %s - %s (LKR %.2f) - Website Stock: %d%n",
                item.getCode(), item.getName(), item.getPrice(), websiteStock);

            System.out.print("Qty: ");
            int qty = Integer.parseInt(sc.nextLine().trim());

            if (qty > websiteStock) {
                System.out.println("Not enough stock available. Available: " + websiteStock);
                return;
            }

            cart.add(code, qty);
            System.out.println("✓ Added");
        } catch (Exception e) {
            System.out.println("Item not found or error: " + e.getMessage());
        }
    }

    // simple "edit": set new qty (0 removes)
    private void edit(Scanner sc) {
        System.out.print("Item code to edit: ");
        String code = sc.nextLine().trim().toUpperCase();
        System.out.print("New qty (0 to remove): ");
        int qty = Integer.parseInt(sc.nextLine().trim());
        cart.remove(code);
        if (qty > 0) cart.add(code, qty);
        System.out.println("✓ Updated");
    }

    private void viewCart() {
        List<CartItem> list = cart.items();
        if (list.isEmpty()) { System.out.println("(empty)"); return; }
        double sub=0, disc=0, total=0;
        System.out.println("CODE | NAME | UNIT PRICE | QTY | DISC% | DISC AMT | LINE TOTAL");
        for (CartItem ci : list) {
            System.out.printf("%s | %s | LKR %,.2f | %d | %.2f | LKR %,.2f | LKR %,.2f%n",
                    ci.getCode(), ci.getName(), ci.getUnitPrice(), ci.getQty(),
                    ci.getDiscPct(), ci.getDiscAmt(), ci.getLineTotal());
            sub   += ci.getUnitPrice() * ci.getQty();
            disc  += ci.getDiscAmt();
            total += ci.getLineTotal();
        }
        System.out.printf("Subtotal: LKR %,.2f  Discount: LKR %,.2f  Total: LKR %,.2f%n", sub, disc, total);
    }

    private void checkout(Scanner sc) {
        if (cart.items().isEmpty()) { System.out.println("Cart is empty."); return; }

        System.out.println("""
                Payment method:
                1) Cash on Delivery
                2) Card
                """);
        System.out.print("Select: ");
        String p = sc.nextLine().trim();
        String label;

        switch (p) {
            case "1" -> label = "CASH ON DELIVERY";
            case "2" -> {
                label = "CARD";
                System.out.print("Card number: "); sc.nextLine();     // keep simple
                System.out.print("Name on card: "); sc.nextLine();
                System.out.print("Expiry (MM/YY): "); sc.nextLine();
                System.out.print("CVV: "); sc.nextLine();
                // we don't actually charge; assignment scope
            }
            default -> { System.out.println("Invalid payment option."); return; }
        }

        // Use correct checkout method - assuming customer has userId 1 (or generate one)
        Receipt r = checkout.checkout(1, cart.items());
        printReceipt(r, label);
    }

    private void printReceipt(Receipt r, String payLabel) {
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
                    item.getCode(), item.getName(), item.getQty(),
                    item.getUnitPrice(), item.getDiscountPct(), finalLineTotal);

            subtotal += lineTotal;
            totalDiscount += discountAmt;
        }

        System.out.printf("Subtotal: LKR %,.2f%nDiscount: LKR %,.2f%nTotal: LKR %,.2f%n",
                subtotal, totalDiscount, r.getTotal());
        System.out.printf("Paid via: %s%n", payLabel);
        System.out.println("===================\n");
    }
}
