package org.example.application.usecase;

import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Item;

import java.util.List;

public class ItemService implements ItemUseCase {
    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public Item addItem(String code, String name, double price, int restockLevel) {
        Item item = new Item(code, name, price, restockLevel);
        return itemRepository.save(item);
    }

    @Override
    public Item findByCode(String code) {
        return itemRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Item not found: " + code));
    }

    @Override
    public void updateItem(String code, String name, double price, int restockLevel) {
        Item existingItem = findByCode(code);
        Item updatedItem = new Item(code, name, price, restockLevel);
        itemRepository.save(updatedItem);
    }

    @Override
    public void deleteItem(String code) {
        itemRepository.deleteByCode(code);
    }

    @Override
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    // Method expected by integration test
    public Item createItem(String code, String name, double price, int restockLevel) {
        return addItem(code, name, price, restockLevel);
    }
}
