package org.example.presentation.cli.controller;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.example.domain.model.Receipt;

import java.util.List;
import java.util.Scanner;

public class CashierController {
    private final CartUseCase cart;
    private final CheckoutUseCase checkout;
    private final ItemUseCase items;
    private final String cashier;         // username

    //  constructor now receives ItemUseCase
    public CashierController(CartUseCase cart,
                             CheckoutUseCase checkout,
                             ItemUseCase items,
                             String cashierUsername) {
        this.cart = cart;
        this.checkout = checkout;
        this.items = items;
        this.cashier = cashierUsername;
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
                    case "0" -> { return; }
                    default -> System.out.println("Invalid");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
    }


    private void add(Scanner sc) {
        // For now, let's create a simple list since we don't have a list method
        // You may need to implement a getAllItems() method in ItemUseCase
        System.out.println("Enter item code to add:");
        System.out.print("Item code: ");
        String code = sc.nextLine().trim().toUpperCase();

        // Try to find the item to verify it exists
        try {
            Item item = items.findByCode(code);
            System.out.printf("Found: %s - %s (LKR %.2f)%n",
                item.getCode(), item.getName(), item.getPrice());

            System.out.print("Qty: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            cart.add(code, qty);
            System.out.println("✓ Added");
        } catch (Exception e) {
            System.out.println("Item not found or error: " + e.getMessage());
        }
    }

    private void remove(Scanner sc) {
        System.out.print("Item code: ");
        cart.remove(sc.nextLine().trim().toUpperCase());
        System.out.println("✓ Removed");
    }

    private void view() {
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

    private void pay(Scanner sc) {
        List<CartItem> cartItems = cart.items();
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.print("Cash given: ");
        double cash = Double.parseDouble(sc.nextLine().trim());

        // Use the correct checkout method - assuming we need a userId (0 for cashier transactions)
        Receipt r = checkout.checkout(0, cartItems);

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
        System.out.printf("Cash: LKR %,.2f  Change: LKR %,.2f%n",
                cash, cash - r.getTotal());
        System.out.println("===================\n");
    }
}
