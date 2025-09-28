package org.example.infrastructure.config;

import org.example.application.ports.in.AuthUseCase;
import org.example.application.usecase.AuthService;
import org.example.application.usecase.ReportService;

import org.example.application.ports.out.UserRepository;
import org.example.infrastructure.persistence.DatabaseUserRepository;
import org.example.application.ports.in.*;
import org.example.application.ports.out.*;
import org.example.application.usecase.*;
import org.example.domain.policy.ExpiryFirstFefoPicker;
import org.example.domain.policy.FefoPicker;
import org.example.infrastructure.persistence.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.example.domain.enums.StockLocation;
import java.sql.*;

public final class Wiring {

    // Static instance for global access
    private static Wiring instance;

    private final Database database;

    // Repositories
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final BatchRepository batchRepository;
    private final DiscountRepository discountRepository;
    private final BillRepository billRepository;
    private final MovementRepository movementRepository;
    private final StockRepository stockRepository;

    // Services
    private final AuthService authService;
    private final ItemService itemService;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final BatchService batchService;
    private final ReportService reportService;

    private Wiring(Database database) {
        this.database = database;

        // Initialize repositories
        this.userRepository = new DatabaseUserRepository(database);
        this.itemRepository = new DatabaseItemRepository(database);
        this.batchRepository = new DatabaseBatchRepository(database);
        this.discountRepository = new DatabaseDiscountRepository(database);
        this.billRepository = new DatabaseBillRepository(database);
        this.movementRepository = new DatabaseMovementRepository(database);
        this.stockRepository = new DatabaseStockRepository(database);

        // Initialize services
        this.authService = new AuthService(userRepository);
        this.itemService = new ItemService(itemRepository);
        this.batchService = new BatchService(batchRepository);
        this.cartService = new CartService(itemRepository, discountRepository, batchRepository);
        this.checkoutService = new CheckoutService(billRepository);
        this.reportService = new ReportService(billRepository, batchRepository, itemRepository, movementRepository, stockRepository);

        // Ensure necessary tables exist (create if missing) to support persistence
        try {
            ensureBatchesTableExists();
        } catch (Exception e) {
            System.out.println("Warning: could not ensure batches table exists: " + e.getMessage());
        }

        // --- Seed sample data for demo runs (if no items present) ---
    }

    // Public getter methods for services
    public AuthService getAuthService() {
        return authService;
    }

    public ItemService getItemService() {
        return itemService;
    }

    public CartService getCartService() {
        return cartService;
    }

    public CheckoutService getCheckoutService() {
        return checkoutService;
    }

    public BatchService getBatchService() {
        return batchService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    // Repository getters (if needed)
    public UserRepository getUserRepository() {
        return userRepository;
    }

    public ItemRepository getItemRepository() {
        return itemRepository;
    }

    public BatchRepository getBatchRepository() {
        return batchRepository;
    }

    public DiscountRepository getDiscountRepository() {
        return discountRepository;
    }

    public BillRepository getBillRepository() {
        return billRepository;
    }

    public MovementRepository getMovementRepository() {
        return movementRepository;
    }

    public StockRepository getStockRepository() {
        return stockRepository;
    }

    // Static method for report use case
    public static Wiring getInstance() {
        if (instance == null) {
            instance = new Wiring(new Database());
        }
        return instance;
    }

    // Static convenience methods
    public static AuthUseCase authUseCase() {
        return getInstance().getAuthService();
    }

    public static ItemUseCase itemUseCase() {
        return getInstance().getItemService();
    }

    public static BatchUseCase manageBatchUseCase() {
        return getInstance().getBatchService();
    }

    public static MoveStockUseCase moveStockUseCase() {
        return new MoveStockService(
            getInstance().batchRepository,
            getInstance().stockRepository,
            getInstance().movementRepository,
            new ExpiryFirstFefoPicker()
        );
    }

    public static DiscountUseCase discountUseCase() {
        return new DiscountService(getInstance().discountRepository);
    }

    public static ReportUseCase reportUseCase() {
        return getInstance().reportService;
    }

    public static CartUseCase cartUseCase() {
        return getInstance().getCartService();
    }

    public static CheckoutUseCase checkoutUseCase(CartUseCase cartUseCase) {
        return getInstance().getCheckoutService();
    }

    public static CheckoutUseCase onlineCheckoutUseCase(CartUseCase cartUseCase) {
        return getInstance().getCheckoutService();
    }

    public static StockRepository stockRepository() {
        return getInstance().getStockRepository();
    }

    // Create batches table if it doesn't exist so save operations succeed
    private void ensureBatchesTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS batches (" +
                "id BIGINT NOT NULL PRIMARY KEY, " +
                "item_code VARCHAR(50) NOT NULL, " +
                "purchased_on DATE NOT NULL, " +
                "qty_initial INT NOT NULL, " +
                "qty_available INT NOT NULL, " +
                "expires_on DATE, " +
                "CONSTRAINT fk_batches_item FOREIGN KEY (item_code) REFERENCES items(code) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.execute();
        } catch (SQLException e) {
            // If the DB connection cannot be used to create tables, warn and continue (app may be running in in-memory/test mode)
            System.out.println("Could not create batches table: " + e.getMessage());
        }
    }
}
