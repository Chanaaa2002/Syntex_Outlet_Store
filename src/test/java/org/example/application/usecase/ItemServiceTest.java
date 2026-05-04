package org.example.application.usecase;

import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ItemService Tests")
class ItemServiceTest {

    @Test
    @DisplayName("Should add item successfully")
    void shouldAddItemSuccessfully() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        Item item = service.addItem("APPLE001", "Red Apple", 100.0, 50);

        assertThat(item.getCode()).isEqualTo("APPLE001");
        assertThat(item.getName()).isEqualTo("Red Apple");
        assertThat(item.getPrice()).isEqualTo(100.0);
        assertThat(item.getRestockLevel()).isEqualTo(50);
        assertThat(repository.findByCode("APPLE001")).isPresent();
    }

    @Test
    @DisplayName("Should find item by code")
    void shouldFindItemByCode() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        service.addItem("MILK001", "Fresh Milk", 250.0, 30);

        Item found = service.findByCode("MILK001");

        assertThat(found.getName()).isEqualTo("Fresh Milk");
        assertThat(found.getPrice()).isEqualTo(250.0);
    }

    @Test
    @DisplayName("Should throw error when item is not found")
    void shouldThrowErrorWhenItemNotFound() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        assertThatThrownBy(() -> service.findByCode("UNKNOWN001"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Item not found: UNKNOWN001");
    }

    @Test
    @DisplayName("Should update item successfully")
    void shouldUpdateItemSuccessfully() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        service.addItem("BREAD001", "White Bread", 180.0, 20);

        service.updateItem("BREAD001", "Brown Bread", 200.0, 25);

        Item updated = service.findByCode("BREAD001");

        assertThat(updated.getName()).isEqualTo("Brown Bread");
        assertThat(updated.getPrice()).isEqualTo(200.0);
        assertThat(updated.getRestockLevel()).isEqualTo(25);
    }

    @Test
    @DisplayName("Should not update item when code does not exist")
    void shouldNotUpdateItemWhenCodeDoesNotExist() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        assertThatThrownBy(() -> service.updateItem("NOITEM001", "Missing", 100.0, 10))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Item not found: NOITEM001");
    }

    @Test
    @DisplayName("Should delete item successfully")
    void shouldDeleteItemSuccessfully() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        service.addItem("RICE001", "Rice Pack", 500.0, 40);

        service.deleteItem("RICE001");

        assertThat(repository.findByCode("RICE001")).isEmpty();
    }

    @Test
    @DisplayName("Should return all items")
    void shouldReturnAllItems() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        service.addItem("APPLE001", "Red Apple", 100.0, 50);
        service.addItem("MILK001", "Fresh Milk", 250.0, 30);

        List<Item> items = service.getAllItems();

        assertThat(items).hasSize(2);
        assertThat(items)
                .extracting(Item::getCode)
                .containsExactlyInAnyOrder("APPLE001", "MILK001");
    }

    @Test
    @DisplayName("createItem should call addItem behavior")
    void createItemShouldCallAddItemBehavior() {
        FakeItemRepository repository = new FakeItemRepository();
        ItemService service = new ItemService(repository);

        Item item = service.createItem("TEA001", "Ceylon Tea", 350.0, 15);

        assertThat(item.getCode()).isEqualTo("TEA001");
        assertThat(repository.findByCode("TEA001")).isPresent();
    }

    static class FakeItemRepository implements ItemRepository {

        private final Map<String, Item> items = new HashMap<>();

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
}