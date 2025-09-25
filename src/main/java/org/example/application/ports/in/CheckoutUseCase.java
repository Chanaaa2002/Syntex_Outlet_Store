package org.example.application.ports.in;

import org.example.domain.model.Receipt;
import org.example.domain.model.CartItem;
import java.util.List;

public interface CheckoutUseCase {
    Receipt checkout(int userId, List<CartItem> cartItems);
}
