package org.example.application.ports.in;

import org.example.domain.enums.StockLocation;

public interface MoveStockUseCase {
    void move(String itemCode, int qty, StockLocation destination);
}
