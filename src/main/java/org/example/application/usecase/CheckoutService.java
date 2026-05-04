package org.example.application.usecase;

import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.out.BillRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Bill;
import org.example.domain.model.BillLine;
import org.example.domain.model.CartItem;
import org.example.domain.model.Receipt;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CheckoutService implements CheckoutUseCase {

    private final BillRepository billRepository;
    private final StockRepository stockRepository;

    // Old constructor kept so old code/tests still work
    public CheckoutService(BillRepository billRepository) {
        this(billRepository, null);
    }

    // New constructor supports stock reduction
    public CheckoutService(BillRepository billRepository, StockRepository stockRepository) {
        if (billRepository == null) {
            throw new IllegalArgumentException("BillRepository cannot be null");
        }

        this.billRepository = billRepository;
        this.stockRepository = stockRepository;
    }

    // Default checkout = in-store checkout, so reduce SHELF stock
    @Override
    public Receipt checkout(int userId, List<CartItem> cartItems) {
        return checkoutFromLocation(userId, cartItems, StockLocation.SHELF);
    }

    // This can be used for online checkout too
    public Receipt checkoutFromLocation(int userId, List<CartItem> cartItems, StockLocation stockLocation) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("Cart cannot be empty during checkout");
        }

        if (stockLocation == null) {
            throw new RuntimeException("Stock location cannot be null");
        }

        if (stockRepository != null) {
            reduceStock(cartItems, stockLocation);
        }

        List<BillLine> billLines = cartItems.stream()
                .map(item -> new BillLine(
                        item.getCode(),
                        item.getName(),
                        item.getUnitPrice(),
                        item.getQty(),
                        item.getDiscPct()
                ))
                .collect(Collectors.toList());

        double total = cartItems.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum();

        total = roundToTwoDecimals(total);

        long billId = System.currentTimeMillis();
        LocalDate billDate = LocalDate.now();

        Bill bill = new Bill(
                billId,
                userId,
                billDate,
                billLines,
                total
        );

        billRepository.save(bill);

        return new Receipt(
                billId,
                userId,
                billDate,
                billLines,
                total
        );
    }

    private void reduceStock(List<CartItem> cartItems, StockLocation stockLocation) {
        for (CartItem item : cartItems) {
            int currentQty = stockRepository.getQty(item.getCode(), stockLocation);

            if (currentQty < item.getQty()) {
                throw new RuntimeException("Insufficient stock for item: " + item.getCode());
            }

            int newQty = currentQty - item.getQty();
            stockRepository.updateStock(item.getCode(), stockLocation, newQty);
        }
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}