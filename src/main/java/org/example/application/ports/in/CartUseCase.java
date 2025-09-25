package org.example.application.ports.in;

import org.example.domain.model.CartItem;
import java.util.List;

public interface CartUseCase {
    void add(String itemCode, int qty);
    void remove(String itemCode);
    void clear();
    List<CartItem> items();     // read-only snapshot
}
