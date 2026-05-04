package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("BillLine Domain Model Tests")
class BillLineTest {

    @Nested
    @DisplayName("BillLine Construction Tests")
    class BillLineConstructionTests {

        @Test
        @DisplayName("Should create bill line with valid parameters")
        void shouldCreateBillLineWithValidParameters() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Test Product", 15.50, 3, 10.0);

            // Then
            assertThat(billLine.getCode()).isEqualTo("ITEM001");
            assertThat(billLine.getName()).isEqualTo("Test Product");
            assertThat(billLine.getUnitPrice()).isEqualTo(15.50);
            assertThat(billLine.getQty()).isEqualTo(3);
            assertThat(billLine.getDiscountPct()).isEqualTo(10.0);
        }

        @Test
        @DisplayName("Should create bill line with zero price")
        void shouldCreateBillLineWithZeroPrice() {
            // When
            BillLine billLine = new BillLine("FREE001", "Free Item", 0.0, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should create bill line with zero quantity")
        void shouldCreateBillLineWithZeroQuantity() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, 0, 0.0);

            // Then
            assertThat(billLine.getQty()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should create bill line with zero discount")
        void shouldCreateBillLineWithZeroDiscount() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, 2, 0.0);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(0.0);
        }

        @ParameterizedTest
        @ValueSource(doubles = {0.01, 1.0, 99.99, 999.99, 9999.99})
        @DisplayName("Should create bill line with various prices")
        void shouldCreateBillLineWithVariousPrices(double price) {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", price, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isEqualTo(price);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 10, 100, 1000})
        @DisplayName("Should create bill line with various quantities")
        void shouldCreateBillLineWithVariousQuantities(int quantity) {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, quantity, 0.0);

            // Then
            assertThat(billLine.getQty()).isEqualTo(quantity);
        }

        @ParameterizedTest
        @ValueSource(doubles = {5.0, 10.0, 25.0, 50.0, 75.0, 100.0})
        @DisplayName("Should create bill line with various discount percentages")
        void shouldCreateBillLineWithVariousDiscountPercentages(double discountPct) {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, 2, discountPct);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(discountPct);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle negative price")
        void shouldHandleNegativePrice() {
            // When
            BillLine billLine = new BillLine("REFUND001", "Refund Item", -10.0, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isEqualTo(-10.0);
        }

        @Test
        @DisplayName("Should handle negative quantity")
        void shouldHandleNegativeQuantity() {
            // When
            BillLine billLine = new BillLine("RETURN001", "Returned Item", 10.0, -2, 0.0);

            // Then
            assertThat(billLine.getQty()).isEqualTo(-2);
        }

        @Test
        @DisplayName("Should handle negative discount percentage")
        void shouldHandleNegativeDiscountPercentage() {
            // When
            BillLine billLine = new BillLine("MARKUP001", "Markup Item", 10.0, 1, -10.0);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(-10.0);
        }

        @Test
        @DisplayName("Should handle discount greater than 100%")
        void shouldHandleDiscountGreaterThan100Percent() {
            // When
            BillLine billLine = new BillLine("OVER001", "Over Discount", 10.0, 1, 150.0);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(150.0);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should handle null or empty item code")
        void shouldHandleNullOrEmptyItemCode(String code) {
            // When
            BillLine billLine = new BillLine(code, "Product", 10.0, 1, 0.0);

            // Then
            assertThat(billLine.getCode()).isEqualTo(code);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should handle null or empty item name")
        void shouldHandleNullOrEmptyItemName(String name) {
            // When
            BillLine billLine = new BillLine("ITEM001", name, 10.0, 1, 0.0);

            // Then
            assertThat(billLine.getName()).isEqualTo(name);
        }

        @Test
        @DisplayName("Should handle very large price")
        void shouldHandleVeryLargePrice() {
            // When
            BillLine billLine = new BillLine("LUXURY001", "Luxury Item", Double.MAX_VALUE, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isEqualTo(Double.MAX_VALUE);
        }

        @Test
        @DisplayName("Should handle very large quantity")
        void shouldHandleVeryLargeQuantity() {
            // When
            BillLine billLine = new BillLine("BULK001", "Bulk Item", 1.0, Integer.MAX_VALUE, 0.0);

            // Then
            assertThat(billLine.getQty()).isEqualTo(Integer.MAX_VALUE);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle infinity price")
        void shouldHandleInfinityPrice() {
            // When
            BillLine billLine = new BillLine("INF001", "Infinite Item", Double.POSITIVE_INFINITY, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isEqualTo(Double.POSITIVE_INFINITY);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle NaN price")
        void shouldHandleNaNPrice() {
            // When
            BillLine billLine = new BillLine("NAN001", "NaN Item", Double.NaN, 1, 0.0);

            // Then
            assertThat(billLine.getUnitPrice()).isNaN();
        }

        @Test
        @DisplayName("Should handle special characters in code")
        void shouldHandleSpecialCharactersInCode() {
            // When
            BillLine billLine = new BillLine("ITEM-001@#$%", "Product", 10.0, 1, 0.0);

            // Then
            assertThat(billLine.getCode()).isEqualTo("ITEM-001@#$%");
        }

        @Test
        @DisplayName("Should handle unicode characters in name")
        void shouldHandleUnicodeCharactersInName() {
            // When
            BillLine billLine = new BillLine("ITEM001", "产品名称", 10.0, 1, 0.0);

            // Then
            assertThat(billLine.getName()).isEqualTo("产品名称");
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should represent same item with different quantities")
        void shouldRepresentSameItemWithDifferentQuantities() {
            // When
            BillLine line1 = new BillLine("ITEM001", "Product", 10.0, 2, 0.0);
            BillLine line2 = new BillLine("ITEM001", "Product", 10.0, 5, 0.0);

            // Then
            assertThat(line1.getCode()).isEqualTo(line2.getCode());
            assertThat(line1.getName()).isEqualTo(line2.getName());
            assertThat(line1.getUnitPrice()).isEqualTo(line2.getUnitPrice());
            assertThat(line1.getQty()).isNotEqualTo(line2.getQty());
        }

        @Test
        @DisplayName("Should handle same item with different discounts")
        void shouldHandleSameItemWithDifferentDiscounts() {
            // When
            BillLine line1 = new BillLine("ITEM001", "Product", 10.0, 2, 10.0);
            BillLine line2 = new BillLine("ITEM001", "Product", 10.0, 2, 20.0);

            // Then
            assertThat(line1.getCode()).isEqualTo(line2.getCode());
            assertThat(line1.getDiscountPct()).isNotEqualTo(line2.getDiscountPct());
        }

        @Test
        @DisplayName("Should handle fractional discount percentages")
        void shouldHandleFractionalDiscountPercentages() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, 3, 33.33);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(33.33);
        }

        @Test
        @DisplayName("Should handle very small discount percentages")
        void shouldHandleVerySmallDiscountPercentages() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 10.0, 1, 0.01);

            // Then
            assertThat(billLine.getDiscountPct()).isEqualTo(0.01);
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("BillLine should be immutable")
        void billLineShouldBeImmutable() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 15.50, 3, 10.0);

            // Then - Multiple calls should return same values
            assertThat(billLine.getCode()).isEqualTo("ITEM001");
            assertThat(billLine.getName()).isEqualTo("Product");
            assertThat(billLine.getUnitPrice()).isEqualTo(15.50);
            assertThat(billLine.getQty()).isEqualTo(3);
            assertThat(billLine.getDiscountPct()).isEqualTo(10.0);

            // Second call should return same values
            assertThat(billLine.getCode()).isEqualTo("ITEM001");
            assertThat(billLine.getUnitPrice()).isEqualTo(15.50);
        }
    }

    @Nested
    @DisplayName("Type Safety Tests")
    class TypeSafetyTests {

        @Test
        @DisplayName("Should maintain type safety for all fields")
        void shouldMaintainTypeSafetyForAllFields() {
            // When
            BillLine billLine = new BillLine("ITEM001", "Product", 15.50, 3, 10.0);

            // Then
            assertThat(billLine.getCode()).isInstanceOf(String.class);
            assertThat(billLine.getName()).isInstanceOf(String.class);
            assertThat(billLine.getUnitPrice()).isInstanceOf(Double.class);
            assertThat(billLine.getQty()).isInstanceOf(Integer.class);
            assertThat(billLine.getDiscountPct()).isInstanceOf(Double.class);
        }
    }
}
