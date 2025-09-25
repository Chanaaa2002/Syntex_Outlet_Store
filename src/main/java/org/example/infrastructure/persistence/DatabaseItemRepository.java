package org.example.infrastructure.persistence;

import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Item;
import org.example.infrastructure.config.Database;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class DatabaseItemRepository implements ItemRepository {
    private final Database database;
    // In-memory storage for demonstration (replace with actual database operations)
    private final Map<String, Item> items = new ConcurrentHashMap<>();

    public DatabaseItemRepository(Database database) {
        this.database = database;
    }

    @Override
    public Item save(Item item) {
        items.put(item.getCode(), item);
        return item;
    }

    @Override
    public Optional<Item> findByCode(String code) {
        return Optional.ofNullable(items.get(code));
    }

    @Override
    public List<Item> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public void deleteByCode(String code) {
        items.remove(code);
    }

    @Override
    public boolean existsByCode(String code) {
        return items.containsKey(code);
    }
}
