package org.example.presentation.cli;

import org.example.application.ports.in.AuthUseCase;
import org.example.domain.enums.Role;
import org.example.domain.model.User;
import org.example.presentation.cli.controller.CashierController;
import org.example.presentation.cli.controller.ManagerController;
import org.example.infrastructure.config.Wiring;
import org.example.presentation.cli.controller.OnlineController;

import java.util.Scanner;

public class LoginController {
    private final AuthUseCase auth;
    private String loggedInUsername;


    public LoginController(AuthUseCase auth) {
        this.auth = auth;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);

        // Main Menu Section
        System.out.println("\n===============================");
        System.out.println("    Synex Outlet Store (SYOS)");
        System.out.println("===============================");
        System.out.println("1) Login");
        System.out.println("2) Register as Customer");
        System.out.println("3) Exit");
        System.out.print("\nSelect an option (1-3): ");

        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> handleLogin(sc);
            case "2" -> registerCustomer(sc);
            case "3" -> {
                System.out.println("Thank you for visiting SYOS!");
            }
            default -> {
                System.out.println("Invalid option. Please try again.");
                run(); // Restart the menu
            }
        }
    }

    private void handleLogin(Scanner sc) {
        System.out.println("\n*** LOGIN ***");

        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        try {
            // 1) authenticate
            User user = auth.login(username, password);

            // 2) remember username for controllers that need it
            this.loggedInUsername = user.getUsername();

            // 3) route by role (MANAGER / CASHIER / CUSTOMER)
            System.out.println("✔ Login successful! Welcome, " + user.getUsername() + " (" + user.getRole() + ").");
            showRoleBasedMenu(user.getRole());

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            System.out.print("\nWould you like to:\n1) Try login again\n2) Register as new customer\n3) Return to main menu\nSelect option (1-3): ");
            String retryChoice = sc.nextLine().trim();
            switch (retryChoice) {
                case "1" -> handleLogin(sc);
                case "2" -> registerCustomer(sc);
                case "3" -> run();
                default -> {
                    System.out.println("Invalid option. Returning to main menu.");
                    run();
                }
            }
        }
    }


    // Role-based menu for Manager and Cashier
    private void showRoleBasedMenu(Role role) {
        switch (role) {
            case MANAGER -> {
                // Open the full manager stock module (Items, Batches, Move, Discounts)
                new ManagerController(
                        Wiring.itemUseCase(),
                        Wiring.manageBatchUseCase(),
                        Wiring.moveStockUseCase(),
                        Wiring.discountUseCase(),
                        Wiring.reportUseCase()
                ).run();
                // After manager operations, return to main menu
                run();
            }
            case CASHIER -> {
                var cart = Wiring.cartUseCase();
                var checkout = Wiring.checkoutUseCase(cart);
                var items = Wiring.itemUseCase();
                new CashierController(cart, checkout, items, loggedInUsername)
                        .run();
                // After cashier operations, return to main menu
                run();
            }
            case CUSTOMER -> {
                var cart = Wiring.cartUseCase();
                var checkout = Wiring.onlineCheckoutUseCase(cart);  // WEBSITE channel
                var items = Wiring.itemUseCase();
                var stock = Wiring.stockRepository(); // expose a simple getter returning the interface
                new OnlineController(cart, checkout, items, stock, loggedInUsername).run();
                // After customer online shopping, return to main menu
                run();
            }

            default -> System.out.println("Invalid! Please check your credentials.");
        }
    }



    // Handle customer registration
    private void registerCustomer(Scanner sc) {
        System.out.println("\n*** Customer Registration ***");
        System.out.print("Enter new Username: ");
        String username = sc.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty. Registration cancelled.");
            return;
        }

        System.out.print("Enter new Password: ");
        String password = sc.nextLine();

        try {
            // Create the customer account
            User newUser = auth.register(username, password);
            System.out.println("\n✔ Customer registered successfully! Welcome, " + newUser.getUsername() + "!");
            System.out.println("You can now log in with your credentials.");

            // Optional: jump straight to the online shop
            System.out.print("\nWould you like to start shopping now? (y/n): ");
            String continueChoice = sc.nextLine().trim();

            if (continueChoice.equalsIgnoreCase("y")) {
                // store username and open the CUSTOMER flow
                this.loggedInUsername = newUser.getUsername();
                showRoleBasedMenu(newUser.getRole());
            }
            // else just return to main menu

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            System.out.println("Please try again with different credentials.");
        }
    }

}
