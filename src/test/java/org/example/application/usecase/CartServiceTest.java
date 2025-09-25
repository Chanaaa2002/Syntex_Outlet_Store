package org.example.application.usecase;

import org.example.application.ports.out.BatchRepository;
import org.example.application.ports.out.DiscountRepository;
import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Batch;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService Use Case Tests")
class CartServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private DiscountRepository discountRepository;

    @Mock
    private BatchRepository batchRepository;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(itemRepository, discountRepository, batchRepository);
    }

    @Nested
    @DisplayName("Add Item Tests")
    class AddItemTests {

        @Test
        @DisplayName("Should add new item to empty cart")
        void shouldAddNewItemToEmptyCart() {
            // Given
            String itemCode = "ITEM001";
            int quantity = 2;
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            // When
            cartService.add(itemCode, quantity);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(1);

            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getCode()).isEqualTo(itemCode);
            assertThat(cartItem.getName()).isEqualTo("Test Product");
            assertThat(cartItem.getUnitPrice()).isEqualTo(10.0);
            assertThat(cartItem.getQty()).isEqualTo(2);
            assertThat(cartItem.getDiscPct()).isEqualTo(0.0);

            verify(itemRepository).findByCode(itemCode);
            verify(batchRepository).findByItemCodeOrderByExpiry(itemCode);
        }

        @Test
        @DisplayName("Should add item with discount from batch")
        void shouldAddItemWithDiscountFromBatch() {
            // Given
            String itemCode = "ITEM001";
            int quantity = 2;
            Item item = new Item(itemCode, "Test Product", 10.0, 5);
            Batch batch = new Batch(1L, itemCode, LocalDate.now(), 100, 50, LocalDate.now().plusDays(30));

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Arrays.asList(batch));
            when(discountRepository.getBatchDiscount(1L)).thenReturn(15.0);

            // When
            cartService.add(itemCode, quantity);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(1);

            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getDiscPct()).isEqualTo(15.0);

            verify(itemRepository).findByCode(itemCode);
            verify(batchRepository).findByItemCodeOrderByExpiry(itemCode);
            verify(discountRepository).getBatchDiscount(1L);
        }

        @Test
        @DisplayName("Should accumulate quantity for existing item")
        void shouldAccumulateQuantityForExistingItem() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            // When
            cartService.add(itemCode, 2);
            cartService.add(itemCode, 3);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(1);

            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getQty()).isEqualTo(5);

            verify(itemRepository, times(2)).findByCode(itemCode);
        }

        @Test
        @DisplayName("Should find best discount among multiple batches")
        void shouldFindBestDiscountAmongMultipleBatches() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            Batch batch1 = new Batch(1L, itemCode, LocalDate.now(), 100, 50, LocalDate.now().plusDays(30));
            Batch batch2 = new Batch(2L, itemCode, LocalDate.now(), 80, 40, LocalDate.now().plusDays(60));
            Batch batch3 = new Batch(3L, itemCode, LocalDate.now(), 60, 30, LocalDate.now().plusDays(90));

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Arrays.asList(batch1, batch2, batch3));
            when(discountRepository.getBatchDiscount(1L)).thenReturn(10.0);
            when(discountRepository.getBatchDiscount(2L)).thenReturn(25.0); // Best discount
            when(discountRepository.getBatchDiscount(3L)).thenReturn(15.0);

            // When
            cartService.add(itemCode, 2);

            // Then
            List<CartItem> cartItems = cartService.items();
            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getDiscPct()).isEqualTo(25.0);

            verify(discountRepository).getBatchDiscount(1L);
            verify(discountRepository).getBatchDiscount(2L);
            verify(discountRepository).getBatchDiscount(3L);
        }

        @Test
        @DisplayName("Should handle null discount from batch")
        void shouldHandleNullDiscountFromBatch() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);
            Batch batch = new Batch(1L, itemCode, LocalDate.now(), 100, 50, LocalDate.now().plusDays(30));

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Arrays.asList(batch));
            when(discountRepository.getBatchDiscount(1L)).thenReturn(null);

            // When
            cartService.add(itemCode, 2);

            // Then
            List<CartItem> cartItems = cartService.items();
            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getDiscPct()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should fail when item not found")
        void shouldFailWhenItemNotFound() {
            // Given
            String itemCode = "NONEXISTENT";

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> cartService.add(itemCode, 2))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("item not found");

            verify(itemRepository).findByCode(itemCode);
            verifyNoInteractions(batchRepository, discountRepository);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 100, 1000})
        @DisplayName("Should add various quantities")
        void shouldAddVariousQuantities(int quantity) {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            // When
            cartService.add(itemCode, quantity);

            // Then
            List<CartItem> cartItems = cartService.items();
            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getQty()).isEqualTo(quantity);
        }

        @Test
        @DisplayName("Should handle zero quantity")
        void shouldHandleZeroQuantity() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            // When
            cartService.add(itemCode, 0);

            // Then
            List<CartItem> cartItems = cartService.items();
            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getQty()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should handle negative quantity")
        void shouldHandleNegativeQuantity() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            // When
            cartService.add(itemCode, -5);

            // Then
            List<CartItem> cartItems = cartService.items();
            CartItem cartItem = cartItems.get(0);
            assertThat(cartItem.getQty()).isEqualTo(-5);
        }

        @Test
        @DisplayName("Should handle multiple different items")
        void shouldHandleMultipleDifferentItems() {
            // Given
            Item item1 = new Item("ITEM001", "Product 1", 10.0, 5);
            Item item2 = new Item("ITEM002", "Product 2", 20.0, 10);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item1));
            when(itemRepository.findByCode("ITEM002")).thenReturn(Optional.of(item2));
            when(batchRepository.findByItemCodeOrderByExpiry(anyString())).thenReturn(Collections.emptyList());

            // When
            cartService.add("ITEM001", 2);
            cartService.add("ITEM002", 3);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(2);

            CartItem item1Cart = cartItems.stream().filter(ci -> ci.getCode().equals("ITEM001")).findFirst().orElse(null);
            CartItem item2Cart = cartItems.stream().filter(ci -> ci.getCode().equals("ITEM002")).findFirst().orElse(null);

            assertThat(item1Cart).isNotNull();
            assertThat(item1Cart.getQty()).isEqualTo(2);
            assertThat(item2Cart).isNotNull();
            assertThat(item2Cart.getQty()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Remove Item Tests")
    class RemoveItemTests {

        @Test
        @DisplayName("Should remove existing item from cart")
        void shouldRemoveExistingItemFromCart() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Collections.emptyList());

            cartService.add(itemCode, 2);

            // When
            cartService.remove(itemCode);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).isEmpty();
        }

        @Test
        @DisplayName("Should handle removing non-existent item")
        void shouldHandleRemovingNonExistentItem() {
            // When & Then - Should not throw exception
            assertThatCode(() -> cartService.remove("NONEXISTENT"))
                    .doesNotThrowAnyException();

            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).isEmpty();
        }

        @Test
        @DisplayName("Should remove specific item without affecting others")
        void shouldRemoveSpecificItemWithoutAffectingOthers() {
            // Given
            Item item1 = new Item("ITEM001", "Product 1", 10.0, 5);
            Item item2 = new Item("ITEM002", "Product 2", 20.0, 10);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item1));
            when(itemRepository.findByCode("ITEM002")).thenReturn(Optional.of(item2));
            when(batchRepository.findByItemCodeOrderByExpiry(anyString())).thenReturn(Collections.emptyList());

            cartService.add("ITEM001", 2);
            cartService.add("ITEM002", 3);

            // When
            cartService.remove("ITEM001");

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(1);
            assertThat(cartItems.get(0).getCode()).isEqualTo("ITEM002");
        }

        @Test
        @DisplayName("Should handle null item code")
        void shouldHandleNullItemCode() {
            // When & Then - Should not throw exception
            assertThatCode(() -> cartService.remove(null))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Clear Cart Tests")
    class ClearCartTests {

        @Test
        @DisplayName("Should clear empty cart")
        void shouldClearEmptyCart() {
            // When
            cartService.clear();

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).isEmpty();
        }

        @Test
        @DisplayName("Should clear cart with items")
        void shouldClearCartWithItems() {
            // Given
            Item item1 = new Item("ITEM001", "Product 1", 10.0, 5);
            Item item2 = new Item("ITEM002", "Product 2", 20.0, 10);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item1));
            when(itemRepository.findByCode("ITEM002")).thenReturn(Optional.of(item2));
            when(batchRepository.findByItemCodeOrderByExpiry(anyString())).thenReturn(Collections.emptyList());

            cartService.add("ITEM001", 2);
            cartService.add("ITEM002", 3);

            // When
            cartService.clear();

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).isEmpty();
        }

        @Test
        @DisplayName("Should allow adding items after clear")
        void shouldAllowAddingItemsAfterClear() {
            // Given
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry("ITEM001")).thenReturn(Collections.emptyList());

            cartService.add("ITEM001", 2);
            cartService.clear();

            // When
            cartService.add("ITEM001", 3);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(1);
            assertThat(cartItems.get(0).getQty()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Items List Tests")
    class ItemsListTests {

        @Test
        @DisplayName("Should return empty list for empty cart")
        void shouldReturnEmptyListForEmptyCart() {
            // When
            List<CartItem> cartItems = cartService.items();

            // Then
            assertThat(cartItems).isEmpty();
            assertThat(cartItems).isNotNull();
        }

        @Test
        @DisplayName("Should return copy of cart items")
        void shouldReturnCopyOfCartItems() {
            // Given
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry("ITEM001")).thenReturn(Collections.emptyList());

            cartService.add("ITEM001", 2);

            // When
            List<CartItem> cartItems1 = cartService.items();
            List<CartItem> cartItems2 = cartService.items();

            // Then
            assertThat(cartItems1).isNotSameAs(cartItems2);
            assertThat(cartItems1).hasSize(1);
            assertThat(cartItems2).hasSize(1);
        }

        @Test
        @DisplayName("Should maintain insertion order")
        void shouldMaintainInsertionOrder() {
            // Given
            Item item1 = new Item("ITEM001", "Product 1", 10.0, 5);
            Item item2 = new Item("ITEM002", "Product 2", 20.0, 10);
            Item item3 = new Item("ITEM003", "Product 3", 30.0, 15);

            when(itemRepository.findByCode("ITEM001")).thenReturn(Optional.of(item1));
            when(itemRepository.findByCode("ITEM002")).thenReturn(Optional.of(item2));
            when(itemRepository.findByCode("ITEM003")).thenReturn(Optional.of(item3));
            when(batchRepository.findByItemCodeOrderByExpiry(anyString())).thenReturn(Collections.emptyList());

            // When
            cartService.add("ITEM002", 2);
            cartService.add("ITEM001", 1);
            cartService.add("ITEM003", 3);

            // Then
            List<CartItem> cartItems = cartService.items();
            assertThat(cartItems).hasSize(3);
            assertThat(cartItems.get(0).getCode()).isEqualTo("ITEM002");
            assertThat(cartItems.get(1).getCode()).isEqualTo("ITEM001");
            assertThat(cartItems.get(2).getCode()).isEqualTo("ITEM003");
        }
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create CartService with valid repositories")
        void shouldCreateCartServiceWithValidRepositories() {
            // When
            CartService service = new CartService(itemRepository, discountRepository, batchRepository);

            // Then
            assertThat(service).isNotNull();
            assertThat(service.items()).isEmpty();
        }

        @Test
        @DisplayName("Should handle null repositories gracefully at construction")
        void shouldHandleNullRepositoriesGracefullyAtConstruction() {
            // When & Then - Should not throw exception at construction
            assertThatCode(() -> new CartService(null, null, null))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when using service with null item repository")
        void shouldFailWhenUsingServiceWithNullItemRepository() {
            // Given
            CartService service = new CartService(null, discountRepository, batchRepository);

            // When & Then
            assertThatThrownBy(() -> service.add("ITEM001", 1))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle repository exceptions during add")
        void shouldHandleRepositoryExceptionsDuringAdd() {
            // Given
            String itemCode = "ITEM001";

            when(itemRepository.findByCode(itemCode)).thenThrow(new RuntimeException("Database error"));

            // When & Then
            assertThatThrownBy(() -> cartService.add(itemCode, 2))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should handle batch repository exceptions")
        void shouldHandleBatchRepositoryExceptions() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenThrow(new RuntimeException("Batch error"));

            // When & Then
            assertThatThrownBy(() -> cartService.add(itemCode, 2))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Batch error");
        }

        @Test
        @DisplayName("Should handle discount repository exceptions")
        void shouldHandleDiscountRepositoryExceptions() {
            // Given
            String itemCode = "ITEM001";
            Item item = new Item(itemCode, "Test Product", 10.0, 5);
            Batch batch = new Batch(1L, itemCode, LocalDate.now(), 100, 50, LocalDate.now().plusDays(30));

            when(itemRepository.findByCode(itemCode)).thenReturn(Optional.of(item));
            when(batchRepository.findByItemCodeOrderByExpiry(itemCode)).thenReturn(Arrays.asList(batch));
            when(discountRepository.getBatchDiscount(1L)).thenThrow(new RuntimeException("Discount error"));

            // When & Then
            assertThatThrownBy(() -> cartService.add(itemCode, 2))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Discount error");
        }
    }
}
