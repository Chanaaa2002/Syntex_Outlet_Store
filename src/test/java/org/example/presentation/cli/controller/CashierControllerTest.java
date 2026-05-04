package org.example.presentation.cli.controller;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.in.CheckoutUseCase;
import org.example.application.ports.in.ItemUseCase;
import org.example.domain.model.BillLine;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;
import org.example.domain.model.Receipt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CashierControllerTest {

    private final PrintStream originalOut = System.out;
    private final java.io.InputStream originalIn = System.in;

    @AfterEach
    void restoreSystemStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void shouldShowCashierMenuAndExit() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        String output = runController("0\n", cart, checkout, items);

        assertThat(output).contains("[CASHIER]");
        assertThat(output).contains("Add item to cart");
        assertThat(output).contains("Checkout");
    }

    @Test
    void shouldShowInvalidForWrongMenuOption() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        String output = runController("99\n0\n", cart, checkout, items);

        assertThat(output).contains("Invalid");
    }

    @Test
    void shouldAddOneItemToCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        when(items.findByCode("9"))
                .thenReturn(new Item("9", "CREAM", 450.00, 10));

        String input = """
                1
                9
                2
                n
                0
                """;

        String output = runController(input, cart, checkout, items);

        verify(items).findByCode("9");
        verify(cart).add("9", 2);

        assertThat(output).contains("Found: 9 - CREAM");
        assertThat(output).contains("✓ Added to cart");
    }

    @Test
    void shouldRejectInvalidQuantityWhenAddingItem() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        when(items.findByCode("9"))
                .thenReturn(new Item("9", "CREAM", 450.00, 10));

        String input = """
                1
                9
                abc
                n
                0
                """;

        String output = runController(input, cart, checkout, items);

        assertThat(output).contains("Invalid quantity");
        verify(cart, never()).add(anyString(), anyInt());
    }

    @Test
    void shouldRemoveItemFromCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        String input = """
                2
                9
                0
                """;

        String output = runController(input, cart, checkout, items);

        verify(cart).remove("9");
        assertThat(output).contains("✓ Removed");
    }

    @Test
    void shouldShowEmptyCartWhenViewingCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        when(cart.items()).thenReturn(List.of());

        String output = runController("3\n0\n", cart, checkout, items);

        assertThat(output).contains("(empty)");
    }

    @Test
    void shouldShowCartItemsWhenViewingCart() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        when(cart.items()).thenReturn(List.of(
                new CartItem("9", "CREAM", 450.00, 2, 10.0)
        ));

        String output = runController("3\n0\n", cart, checkout, items);

        assertThat(output).contains("CODE | NAME | UNIT PRICE");
        assertThat(output).contains("CREAM");
        assertThat(output).contains("Subtotal");
    }

    @Test
    void shouldRejectCheckoutWhenCartIsEmpty() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        when(cart.items()).thenReturn(List.of());

        String output = runController("4\n0\n", cart, checkout, items);

        assertThat(output).contains("Cart is empty");
        verify(checkout, never()).checkout(anyInt(), anyList());
    }

    @Test
    void shouldCheckoutAndPrintReceipt() {
        CartUseCase cart = mock(CartUseCase.class);
        CheckoutUseCase checkout = mock(CheckoutUseCase.class);
        ItemUseCase items = mock(ItemUseCase.class);

        List<CartItem> cartItems = List.of(
                new CartItem("9", "CREAM", 450.00, 2, 10.0)
        );

        Receipt receipt = new Receipt(
                1001L,
                13,
                LocalDate.of(2026, 5, 4),
                List.of(new BillLine("9", "CREAM", 450.00, 2, 10.0)),
                810.00
        );

        when(cart.items()).thenReturn(cartItems);
        when(checkout.checkout(13, cartItems)).thenReturn(receipt);

        String input = """
                4
                1000
                0
                """;

        String output = runController(input, cart, checkout, items);

        verify(checkout).checkout(13, cartItems);

        assertThat(output).contains("===== RECEIPT =====");
        assertThat(output).contains("Receipt ID: 1001");
        assertThat(output).contains("CREAM");
        assertThat(output).contains("Change");
    }

    private String runController(String input,
                                 CartUseCase cart,
                                 CheckoutUseCase checkout,
                                 ItemUseCase items) {
        ByteArrayInputStream testInput = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        System.setIn(testInput);
        System.setOut(new PrintStream(testOutput));

        CashierController controller = new CashierController(
                cart,
                checkout,
                items,
                "cashier",
                13
        );

        controller.run();

        return testOutput.toString();
    }
}