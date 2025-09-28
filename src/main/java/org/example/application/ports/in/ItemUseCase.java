package org.example.application.ports.in;

import org.example.domain.model.Item;

import java.util.List;

public interface ItemUseCase {
    Item addItem(String code, String name, double price, int restockLevel);
    Item findByCode(String code);
    void updateItem(String code, String name, double price, int restockLevel);
    void deleteItem(String code);
    List<Item> getAllItems();
}
