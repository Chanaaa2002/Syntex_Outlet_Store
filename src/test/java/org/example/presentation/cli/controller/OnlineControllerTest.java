package org.example.presentation.cli.controller;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.BillLine;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.example.domain.model.Receipt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OnlineControllerTest {

    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @AfterEach
    void restoreSystemStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void shouldShowOnlineMenuAndExit() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        String output = runController("0\n", cart, checkout, items, stock);

        assertThat(output).contains("[ONLINE SHOP]");
        assertThat(output).contains("Browse items");
        assertThat(output).contains("Add to cart");
        assertThat(output).contains("Checkout");
    }

    @Test
    void shouldShowInvalidOptionMessage() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        String output = runController("99\n0\n", cart, checkout, items, stock);

        assertThat(output).contains("Invalid");
    }

    @Test
    void shouldBrowseItemsWithWebsiteStock() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.getAllItems()).thenReturn(List.of(
                new Item("APPLE001", "Red Apple", 120.00, 50),
                new Item("MILK001", "Fresh Milk", 250.00, 20)
        ));

        when(stock.getQty("APPLE001", StockLocation.WEBSITE)).thenReturn(30);
        when(stock.getQty("MILK001", StockLocation.WEBSITE)).thenReturn(15);

        String output = runController("1\n0\n", cart, checkout, items, stock);

        verify(items).getAllItems();
        verify(stock).getQty("APPLE001", StockLocation.WEBSITE);
        verify(stock).getQty("MILK001", StockLocation.WEBSITE);

        assertThat(output).contains("CODE | NAME | PRICE | WEBSITE_STOCK");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("MILK001");
        assertThat(output).contains("30");
        assertThat(output).contains("15");
    }

    @Test
    void shouldShowNoItemsAvailableWhenBrowseListEmpty() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.getAllItems()).thenReturn(List.of());

        String output = runController("1\n0\n", cart, checkout, items, stock);

        assertThat(output).contains("No items available.");
    }

    @Test
    void shouldShowNoItemsAvailableWhenBrowseListNull() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.getAllItems()).thenReturn(null);

        String output = runController("1\n0\n", cart, checkout, items, stock);

        assertThat(output).contains("No items available.");
    }

    @Test
    void shouldAddItemToCartWhenEnoughWebsiteStockExists() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.findByCode("APPLE001"))
                .thenReturn(new Item("APPLE001", "Red Apple", 120.00, 50));

        when(stock.getQty("APPLE001", StockLocation.WEBSITE)).thenReturn(20);

        String input = """
                2
                APPLE001
                5
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(items).findByCode("APPLE001");
        verify(stock).getQty("APPLE001", StockLocation.WEBSITE);
        verify(cart).add("APPLE001", 5);

        assertThat(output).contains("Found: APPLE001 - Red Apple");
        assertThat(output).contains("Website Stock: 20");
        assertThat(output).contains("✓ Added");
    }

    @Test
    void shouldNotAddItemWhenWebsiteStockIsInsufficient() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.findByCode("APPLE001"))
                .thenReturn(new Item("APPLE001", "Red Apple", 120.00, 50));

        when(stock.getQty("APPLE001", StockLocation.WEBSITE)).thenReturn(2);

        String input = """
                2
                APPLE001
                5
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(cart, never()).add(anyString(), anyInt());

        assertThat(output).contains("Not enough stock available. Available: 2");
    }

    @Test
    void shouldShowErrorWhenAddingUnknownItem() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.findByCode("WRONG001"))
                .thenThrow(new RuntimeException("Item not found"));

        String input = """
                2
                WRONG001
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(cart, never()).add(anyString(), anyInt());

        assertThat(output).contains("Item not found or error: Item not found");
    }

    @Test
    void shouldShowErrorWhenQuantityIsInvalidWhileAdding() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(items.findByCode("APPLE001"))
                .thenReturn(new Item("APPLE001", "Red Apple", 120.00, 50));

        when(stock.getQty("APPLE001", StockLocation.WEBSITE)).thenReturn(20);

        String input = """
                2
                APPLE001
                abc
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(cart, never()).add(anyString(), anyInt());

        assertThat(output).contains("Item not found or error");
    }

    @Test
    void shouldEditCartAndUpdateQuantity() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        String input = """
                3
                APPLE001
                4
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(cart).remove("APPLE001");
        verify(cart).add("APPLE001", 4);

        assertThat(output).contains("✓ Updated");
    }

    @Test
    void shouldEditCartAndRemoveItemWhenQuantityIsZero() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        String input = """
                3
                APPLE001
                0
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(cart).remove("APPLE001");
        verify(cart, never()).add(anyString(), anyInt());

        assertThat(output).contains("✓ Updated");
    }

    @Test
    void shouldShowEmptyCartWhenViewingCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(cart.items()).thenReturn(List.of());

        String output = runController("4\n0\n", cart, checkout, items, stock);

        assertThat(output).contains("(empty)");
    }

    @Test
    void shouldShowCartItemsWhenViewingCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(cart.items()).thenReturn(List.of(
                new CartItem("APPLE001", "Red Apple", 120.00, 2, 10.0)
        ));

        String output = runController("4\n0\n", cart, checkout, items, stock);

        assertThat(output).contains("CODE | NAME | UNIT PRICE");
        assertThat(output).contains("APPLE001");
        assertThat(output).contains("Subtotal");
    }

    @Test
    void shouldRejectCheckoutWhenCartIsEmpty() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(cart.items()).thenReturn(List.of());

        String output = runController("5\n0\n", cart, checkout, items, stock);

        verify(checkout, never()).checkout(anyInt(), anyList());

        assertThat(output).contains("Cart is empty.");
    }

    @Test
    void shouldCheckoutWithCashOnDelivery() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        List<CartItem> cartItems = List.of(
                new CartItem("APPLE001", "Red Apple", 120.00, 2, 10.0)
        );

        Receipt receipt = new Receipt(
                1001L,
                1,
                LocalDate.of(2026, 5, 4),
                List.of(new BillLine("APPLE001", "Red Apple", 120.00, 2, 10.0)),
                216.00
        );

        when(cart.items()).thenReturn(cartItems);
        when(checkout.checkout(1, cartItems)).thenReturn(receipt);

        String input = """
                5
                1
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(checkout).checkout(1, cartItems);

        assertThat(output).contains("Payment method");
        assertThat(output).contains("===== RECEIPT =====");
        assertThat(output).contains("Paid via: CASH ON DELIVERY");
        assertThat(output).contains("APPLE001");
    }

    @Test
    void shouldCheckoutWithCardPayment() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        List<CartItem> cartItems = List.of(
                new CartItem("MILK001", "Fresh Milk", 250.00, 1, 0.0)
        );

        Receipt receipt = new Receipt(
                1002L,
                1,
                LocalDate.of(2026, 5, 4),
                List.of(new BillLine("MILK001", "Fresh Milk", 250.00, 1, 0.0)),
                250.00
        );

        when(cart.items()).thenReturn(cartItems);
        when(checkout.checkout(1, cartItems)).thenReturn(receipt);

        String input = """
                5
                2
                4111111111111111
                Test User
                12/30
                123
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(checkout).checkout(1, cartItems);

        assertThat(output).contains("Paid via: CARD");
        assertThat(output).contains("MILK001");
    }

    @Test
    void shouldRejectInvalidPaymentOption() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);
        StockRepository stock = mock(StockRepository.class);

        when(cart.items()).thenReturn(List.of(
                new CartItem("APPLE001", "Red Apple", 120.00, 2, 10.0)
        ));

        String input = """
                5
                9
                0
                """;

        String output = runController(input, cart, checkout, items, stock);

        verify(checkout, never()).checkout(anyInt(), anyList());

        assertThat(output).contains("Invalid payment option.");
    }

    private String runController(String input,
                                 CartUseCase cart,
                                 CheckoutUseCase checkout,
                                 ItemUseCase items,
                                 StockRepository stock) {

        ByteArrayInputStream testInput = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        System.setIn(testInput);
        System.setOut(new PrintStream(testOutput));

        OnlineController controller = new OnlineController(
                cart,
                checkout,
                items,
                stock,
                "customer"
        );

        controller.run();

        return testOutput.toString();
    }
}