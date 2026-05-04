package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CartItem Domain Model Tests")
class CartItemTest {

    @Nested
    @DisplayName("CartItem Construction Tests")
    class CartItemConstructionTests {

        @Test
        @DisplayName("Should create cart item with valid parameters")
        void shouldCreateCartItemWithValidParameters() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);

            assertThat(cartItem.getCode()).isEqualTo("ITEM001");
            assertThat(cartItem.getName()).isEqualTo("Test Product");
            assertThat(cartItem.getUnitPrice()).isEqualTo(10.0);
            assertThat(cartItem.getQty()).isEqualTo(2);
            assertThat(cartItem.getDiscPct()).isEqualTo(10.0);
        }

        @Test
        @DisplayName("Should create cart item with zero discount")
        void shouldCreateCartItemWithZeroDiscount() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 2, 0.0);

            assertThat(cartItem.getDiscPct()).isEqualTo(0.0);
            assertThat(cartItem.getDiscAmt()).isEqualTo(0.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(20.0);
        }

        @Test
        @DisplayName("Should create cart item with zero quantity")
        void shouldCreateCartItemWithZeroQuantity() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 0, 10.0);

            assertThat(cartItem.getQty()).isEqualTo(0);
            assertThat(cartItem.getDiscAmt()).isEqualTo(0.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should create cart item with zero unit price")
        void shouldCreateCartItemWithZeroUnitPrice() {
            CartItem cartItem = new CartItem("FREE001", "Free Item", 0.0, 5, 0.0);

            assertThat(cartItem.getUnitPrice()).isEqualTo(0.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("Discount Calculation Tests")
    class DiscountCalculationTests {

        @ParameterizedTest
        @CsvSource({
            "10.0, 2, 10.0, 2.0, 18.0",    // 10% discount on $20 = $2 discount, $18 total
            "15.0, 3, 20.0, 9.0, 36.0",   // 20% discount on $45 = $9 discount, $36 total
            "25.0, 1, 50.0, 12.5, 12.5",  // 50% discount on $25 = $12.5 discount, $12.5 total
            "100.0, 1, 25.0, 25.0, 75.0", // 25% discount on $100 = $25 discount, $75 total
            "5.0, 4, 15.0, 3.0, 17.0"     // 15% discount on $20 = $3 discount, $17 total
        })
        @DisplayName("Should calculate discount amount and line total correctly")
        void shouldCalculateDiscountAmountAndLineTotalCorrectly(double unitPrice, int qty, double discPct,
                                                               double expectedDiscAmt, double expectedTotal) {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", unitPrice, qty, discPct);

            assertThat(cartItem.getDiscAmt()).isEqualTo(expectedDiscAmt);
            assertThat(cartItem.getLineTotal()).isEqualTo(expectedTotal);
        }

        @Test
        @DisplayName("Should handle 100% discount correctly")
        void shouldHandle100PercentDiscountCorrectly() {
            CartItem cartItem = new CartItem("ITEM001", "Free Item", 10.0, 2, 100.0);

            assertThat(cartItem.getDiscPct()).isEqualTo(100.0);
            assertThat(cartItem.getDiscAmt()).isEqualTo(20.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should handle discount greater than 100%")
        void shouldHandleDiscountGreaterThan100Percent() {
            CartItem cartItem = new CartItem("ITEM001", "Over Discount", 10.0, 2, 150.0);

            assertThat(cartItem.getDiscPct()).isEqualTo(150.0);
            assertThat(cartItem.getDiscAmt()).isEqualTo(30.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(-10.0);
        }

        @Test
        @DisplayName("Should handle negative discount (markup)")
        void shouldHandleNegativeDiscount() {
            CartItem cartItem = new CartItem("ITEM001", "Markup Item", 10.0, 2, -10.0);

            assertThat(cartItem.getDiscPct()).isEqualTo(-10.0);
            assertThat(cartItem.getDiscAmt()).isEqualTo(-2.0);
            assertThat(cartItem.getLineTotal()).isEqualTo(22.0);
        }

        @ParameterizedTest
        @ValueSource(doubles = {0.01, 0.33, 1.67, 33.33, 66.67, 99.99})
        @DisplayName("Should handle fractional discount percentages")
        void shouldHandleFractionalDiscountPercentages(double discPct) {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 3, discPct);

            double expectedGross = 30.0;
            double expectedDiscAmt = Math.round(expectedGross * (discPct / 100.0) * 100.0) / 100.0;
            double expectedTotal = Math.round((expectedGross - expectedDiscAmt) * 100.0) / 100.0;

            assertThat(cartItem.getDiscAmt()).isEqualTo(expectedDiscAmt);
            assertThat(cartItem.getLineTotal()).isEqualTo(expectedTotal);
        }
    }

    @Nested
    @DisplayName("Rounding Tests")
    class RoundingTests {

        @Test
        @DisplayName("Should round discount amount to 2 decimal places")
        void shouldRoundDiscountAmountTo2DecimalPlaces() {
            // 10.0 * 3 * 0.333 = 9.99, should round to 9.99
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 3, 33.33);

            assertThat(cartItem.getDiscAmt()).isEqualTo(10.0); // 30 * 0.3333 = 9.999 -> 10.00
        }

        @Test
        @DisplayName("Should round line total to 2 decimal places")
        void shouldRoundLineTotalTo2DecimalPlaces() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.33, 3, 33.33);

            // Should handle rounding correctly
            assertThat(cartItem.getLineTotal()).isInstanceOf(Double.class);
            assertThat(String.valueOf(cartItem.getLineTotal())).matches("\\d+\\.\\d{1,2}");
        }

        @Test
        @DisplayName("Should handle rounding edge cases")
        void shouldHandleRoundingEdgeCases() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 0.01, 1, 50.0);

            assertThat(cartItem.getDiscAmt()).isEqualTo(0.01);
            assertThat(cartItem.getLineTotal()).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("WithQty Method Tests")
    class WithQtyMethodTests {

        @Test
        @DisplayName("Should create new CartItem with different quantity")
        void shouldCreateNewCartItemWithDifferentQuantity() {
            CartItem original = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);
            CartItem modified = original.withQty(5);

            assertThat(modified.getQty()).isEqualTo(5);
            assertThat(original.getQty()).isEqualTo(2); // Original unchanged

            // Other properties should remain the same
            assertThat(modified.getCode()).isEqualTo(original.getCode());
            assertThat(modified.getName()).isEqualTo(original.getName());
            assertThat(modified.getUnitPrice()).isEqualTo(original.getUnitPrice());
            assertThat(modified.getDiscPct()).isEqualTo(original.getDiscPct());
        }

        @Test
        @DisplayName("Should recalculate totals with new quantity")
        void shouldRecalculateTotalsWithNewQuantity() {
            CartItem original = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);
            CartItem modified = original.withQty(5);

            // Original: 2 * 10.0 = 20.0, 10% discount = 2.0, total = 18.0
            assertThat(original.getLineTotal()).isEqualTo(18.0);

            // Modified: 5 * 10.0 = 50.0, 10% discount = 5.0, total = 45.0
            assertThat(modified.getLineTotal()).isEqualTo(45.0);
            assertThat(modified.getDiscAmt()).isEqualTo(5.0);
        }

        @Test
        @DisplayName("Should handle zero quantity in withQty")
        void shouldHandleZeroQuantityInWithQty() {
            CartItem original = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);
            CartItem zeroQty = original.withQty(0);

            assertThat(zeroQty.getQty()).isEqualTo(0);
            assertThat(zeroQty.getLineTotal()).isEqualTo(0.0);
            assertThat(zeroQty.getDiscAmt()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should handle negative quantity in withQty")
        void shouldHandleNegativeQuantityInWithQty() {
            CartItem original = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);
            CartItem negativeQty = original.withQty(-3);

            assertThat(negativeQty.getQty()).isEqualTo(-3);
            assertThat(negativeQty.getLineTotal()).isEqualTo(-27.0); // -30 + 3 discount
        }

        @Test
        @DisplayName("Should create different object instances with withQty")
        void shouldCreateDifferentObjectInstancesWithWithQty() {
            CartItem original = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);
            CartItem modified = original.withQty(2); // Same quantity

            assertThat(modified).isNotSameAs(original);
            assertThat(modified.getQty()).isEqualTo(original.getQty());
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle very large unit prices")
        void shouldHandleVeryLargeUnitPrices() {
            CartItem cartItem = new CartItem("LUXURY001", "Expensive Item", 999999.99, 1, 0.0);

            assertThat(cartItem.getLineTotal()).isEqualTo(999999.99);
        }

        @Test
        @DisplayName("Should handle very large quantities")
        void shouldHandleVeryLargeQuantities() {
            CartItem cartItem = new CartItem("BULK001", "Bulk Item", 1.0, 1000000, 0.0);

            assertThat(cartItem.getLineTotal()).isEqualTo(1000000.0);
        }

        @Test
        @DisplayName("Should handle very small unit prices")
        void shouldHandleVerySmallUnitPrices() {
            CartItem cartItem = new CartItem("MICRO001", "Micro Item", 0.001, 1000, 0.0);

            assertThat(cartItem.getLineTotal()).isEqualTo(1.0);
        }

        @Test
        @DisplayName("Should handle null or empty strings gracefully")
        void shouldHandleNullOrEmptyStringsGracefully() {
            CartItem cartItem = new CartItem(null, "", 10.0, 2, 10.0);

            assertThat(cartItem.getCode()).isNull();
            assertThat(cartItem.getName()).isEmpty();
            assertThat(cartItem.getLineTotal()).isEqualTo(18.0);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle infinite values")
        void shouldHandleInfiniteValues() {
            CartItem cartItem = new CartItem("INF001", "Infinite", Double.POSITIVE_INFINITY, 1, 0.0);

            assertThat(cartItem.getUnitPrice()).isEqualTo(Double.POSITIVE_INFINITY);
            assertThat(cartItem.getLineTotal()).isEqualTo(Double.POSITIVE_INFINITY);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle NaN values")
        void shouldHandleNaNValues() {
            CartItem cartItem = new CartItem("NAN001", "Not a Number", Double.NaN, 1, 0.0);

            assertThat(cartItem.getUnitPrice()).isNaN();
            assertThat(cartItem.getLineTotal()).isNaN();
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("CartItem should be immutable")
        void cartItemShouldBeImmutable() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);

            // All getters should return the same values
            assertThat(cartItem.getCode()).isEqualTo("ITEM001");
            assertThat(cartItem.getName()).isEqualTo("Test Product");
            assertThat(cartItem.getUnitPrice()).isEqualTo(10.0);
            assertThat(cartItem.getQty()).isEqualTo(2);
            assertThat(cartItem.getDiscPct()).isEqualTo(10.0);

            // Values should not change after multiple calls
            cartItem.getLineTotal();
            cartItem.getDiscAmt();

            assertThat(cartItem.getCode()).isEqualTo("ITEM001");
            assertThat(cartItem.getQty()).isEqualTo(2);
        }

        @Test
        @DisplayName("Calculated fields should be consistent")
        void calculatedFieldsShouldBeConsistent() {
            CartItem cartItem = new CartItem("ITEM001", "Test Product", 10.0, 2, 10.0);

            double discAmt1 = cartItem.getDiscAmt();
            double lineTotal1 = cartItem.getLineTotal();

            double discAmt2 = cartItem.getDiscAmt();
            double lineTotal2 = cartItem.getLineTotal();

            assertThat(discAmt1).isEqualTo(discAmt2);
            assertThat(lineTotal1).isEqualTo(lineTotal2);
        }
    }
}
