package org.example.application.ports.out;

import org.example.domain.model.Item;
import java.util.Optional;
import java.util.List;

public interface ItemRepository {
    Item save(Item item);
    Optional<Item> findByCode(String code);
    List<Item> findAll();
    void deleteByCode(String code);
    boolean existsByCode(String code);
}
