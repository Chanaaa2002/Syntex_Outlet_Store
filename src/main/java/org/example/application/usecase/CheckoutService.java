package org.example.application.usecase;

import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.out.BillRepository;
import org.example.domain.model.Receipt;
import org.example.domain.model.CartItem;
import org.example.domain.model.BillLine;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CheckoutService implements CheckoutUseCase {
    private final BillRepository billRepository;

    public CheckoutService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @Override
    public Receipt checkout(int userId, List<CartItem> cartItems) {
        // Convert cart items to bill lines
        List<BillLine> billLines = cartItems.stream()
                .map(item -> new BillLine(item.getCode(), item.getName(),
                                        item.getUnitPrice(), item.getQty(), item.getDiscPct()))
                .collect(Collectors.toList());

        // Calculate total
        double total = cartItems.stream()
                .mapToDouble(CartItem::getLineTotal)
                .sum();

        // Generate receipt ID
        long receiptId = System.currentTimeMillis();

        // Create and save bill (if needed)
        // Bill bill = new Bill(receiptId, userId, LocalDate.now(), billLines, total);
        // billRepository.save(bill);

        // Return receipt
        return new Receipt(receiptId, userId, LocalDate.now(), billLines, total);
    }
}
