package org.example.presentation.cli;

import org.example.application.ports.in.AuthUseCase;
import org.example.domain.model.User;
import org.example.presentation.cli.controller.CashierController;
import org.example.presentation.cli.controller.ManagerController;
import org.example.infrastructure.config.Wiring;
import org.example.presentation.cli.controller.OnlineController;

import java.util.Scanner;

public class LoginController {
    private final AuthUseCase auth;
    private final Scanner sc;
    private String loggedInUsername;

    public LoginController(AuthUseCase auth) {
        this(auth, new Scanner(System.in));
    }

    // Extra constructor for unit tests
    public LoginController(AuthUseCase auth, Scanner sc) {
        this.auth = auth;
        this.sc = sc;
    }

    public void run() {
        System.out.println("\n===============================");
        System.out.println("    Synex Outlet Store (SYOS)");
        System.out.println("===============================");
        System.out.println("1) Login");
        System.out.println("2) Register as Customer");
        System.out.println("3) Exit");
        System.out.print("\nSelect an option (1-3): ");

        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> handleLogin();
            case "2" -> registerCustomer();
            case "3" -> System.out.println("Thank you for visiting SYOS!");
            default -> {
                System.out.println("Invalid option. Please try again.");
                run();
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n*** LOGIN ***");

        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        try {
            User user = auth.login(username, password);

            this.loggedInUsername = user.getUsername();

            System.out.println("✔ Login successful! Welcome, " + user.getUsername() + " (" + user.getRole() + ").");
            showRoleBasedMenu(user);

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            System.out.print("\nWould you like to:\n1) Try login again\n2) Register as new customer\n3) Return to main menu\nSelect option (1-3): ");

            String retryChoice = sc.nextLine().trim();

            switch (retryChoice) {
                case "1" -> handleLogin();
                case "2" -> registerCustomer();
                case "3" -> run();
                default -> {
                    System.out.println("Invalid option. Returning to main menu.");
                    run();
                }
            }
        }
    }

    private void showRoleBasedMenu(User user) {
        switch (user.getRole()) {
            case MANAGER -> {
                new ManagerController(
                        Wiring.itemUseCase(),
                        Wiring.manageBatchUseCase(),
                        Wiring.moveStockUseCase(),
                        Wiring.discountUseCase(),
                        Wiring.reportUseCase()
                ).run();

                run();
            }

            case CASHIER -> {
                var cart = Wiring.cartUseCase();
                var checkout = Wiring.checkoutUseCase(cart);
                var items = Wiring.itemUseCase();

                new CashierController(
                        cart,
                        checkout,
                        items,
                        user.getUsername(),
                        user.getId()
                ).run();

                run();
            }

            case CUSTOMER -> {
                var cart = Wiring.cartUseCase();
                var checkout = Wiring.onlineCheckoutUseCase(cart);
                var items = Wiring.itemUseCase();
                var stock = Wiring.stockRepository();

                new OnlineController(
                        cart,
                        checkout,
                        items,
                        stock,
                        user.getUsername()
                ).run();

                run();
            }

            default -> System.out.println("Invalid! Please check your credentials.");
        }
    }

    private void registerCustomer() {
        System.out.println("\n*** Customer Registration ***");

        System.out.print("Enter new Username: ");
        String username = sc.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty. Registration cant proceed.");
            return;
        }

        System.out.print("Enter new Password: ");
        String password = sc.nextLine();

        try {
            User newUser = auth.register(username, password);

            System.out.println("\n✔ Customer registered successfully! Welcome, " + newUser.getUsername() + "!");
            System.out.println("You can now log in with your credentials.");

            System.out.print("\nWould you like to start shopping now? (y/n): ");
            String continueChoice = sc.nextLine().trim();

            if (continueChoice.equalsIgnoreCase("y")) {
                this.loggedInUsername = newUser.getUsername();
                showRoleBasedMenu(newUser);
            }

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            System.out.println("Please try again with different credentials.");
        }
    }
}