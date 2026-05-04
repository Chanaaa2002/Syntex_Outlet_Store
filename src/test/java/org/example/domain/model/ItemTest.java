package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Item Domain Model Tests")
class ItemTest {

    @Nested
    @DisplayName("Item Construction Tests")
    class ItemConstructionTests {

        @Test
        @DisplayName("Should create item with valid parameters")
        void shouldCreateItemWithValidParameters() {
            Item item = new Item("ITEM001", "Test Product", 19.99, 10);

            assertThat(item.getCode()).isEqualTo("ITEM001");
            assertThat(item.getName()).isEqualTo("Test Product");
            assertThat(item.getPrice()).isEqualTo(19.99);
            assertThat(item.getRestockLevel()).isEqualTo(10);
        }

        @Test
        @DisplayName("Should create item with zero price")
        void shouldCreateItemWithZeroPrice() {
            Item item = new Item("FREE001", "Free Sample", 0.0, 5);

            assertThat(item.getPrice()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should create item with zero restock level")
        void shouldCreateItemWithZeroRestockLevel() {
            Item item = new Item("ITEM001", "Test Product", 19.99, 0);

            assertThat(item.getRestockLevel()).isEqualTo(0);
        }

        @ParameterizedTest
        @ValueSource(doubles = {0.01, 1.0, 99.99, 999.99, 1000000.0})
        @DisplayName("Should create item with various valid prices")
        void shouldCreateItemWithVariousValidPrices(double price) {
            Item item = new Item("ITEM001", "Test Product", price, 10);

            assertThat(item.getPrice()).isEqualTo(price);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 100, 1000, Integer.MAX_VALUE})
        @DisplayName("Should create item with various valid restock levels")
        void shouldCreateItemWithVariousValidRestockLevels(int restockLevel) {
            Item item = new Item("ITEM001", "Test Product", 19.99, restockLevel);

            assertThat(item.getRestockLevel()).isEqualTo(restockLevel);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should allow null or empty item code")
        void shouldAllowNullOrEmptyItemCode(String code) {
            Item item = new Item(code, "Test Product", 19.99, 10);

            assertThat(item.getCode()).isEqualTo(code);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should allow null or empty item name")
        void shouldAllowNullOrEmptyItemName(String name) {
            Item item = new Item("ITEM001", name, 19.99, 10);

            assertThat(item.getName()).isEqualTo(name);
        }
    }

    @Nested
    @DisplayName("Item Getter Tests")
    class ItemGetterTests {

        @Test
        @DisplayName("getCode should return correct code")
        void getCodeShouldReturnCorrectCode() {
            Item item = new Item("SPECIAL123", "Product", 10.0, 5);

            assertThat(item.getCode()).isEqualTo("SPECIAL123");
        }

        @Test
        @DisplayName("getName should return correct name")
        void getNameShouldReturnCorrectName() {
            Item item = new Item("ITEM001", "Amazing Product", 10.0, 5);

            assertThat(item.getName()).isEqualTo("Amazing Product");
        }

        @Test
        @DisplayName("getPrice should return correct price")
        void getPriceShouldReturnCorrectPrice() {
            Item item = new Item("ITEM001", "Product", 25.75, 5);

            assertThat(item.getPrice()).isEqualTo(25.75);
        }

        @Test
        @DisplayName("getRestockLevel should return correct restock level")
        void getRestockLevelShouldReturnCorrectRestockLevel() {
            Item item = new Item("ITEM001", "Product", 10.0, 15);

            assertThat(item.getRestockLevel()).isEqualTo(15);
        }
    }

    @Nested
    @DisplayName("Item Business Logic Tests")
    class ItemBusinessLogicTests {

        @Test
        @DisplayName("Should handle negative prices")
        void shouldHandleNegativePrices() {
            Item item = new Item("ITEM001", "Discount Item", -5.0, 10);

            assertThat(item.getPrice()).isEqualTo(-5.0);
        }

        @Test
        @DisplayName("Should handle negative restock levels")
        void shouldHandleNegativeRestockLevels() {
            Item item = new Item("ITEM001", "Product", 10.0, -5);

            assertThat(item.getRestockLevel()).isEqualTo(-5);
        }

        @Test
        @DisplayName("Should handle very high prices")
        void shouldHandleVeryHighPrices() {
            double highPrice = Double.MAX_VALUE;
            Item item = new Item("LUXURY001", "Luxury Item", highPrice, 1);

            assertThat(item.getPrice()).isEqualTo(highPrice);
        }

        @Test
        @DisplayName("Should handle very small prices")
        void shouldHandleVerySmallPrices() {
            double smallPrice = Double.MIN_VALUE;
            Item item = new Item("MICRO001", "Micro Item", smallPrice, 1000);

            assertThat(item.getPrice()).isEqualTo(smallPrice);
        }

        @Test
        @DisplayName("Should distinguish between items with same name but different codes")
        void shouldDistinguishBetweenItemsWithSameNameButDifferentCodes() {
            Item item1 = new Item("CODE001", "Same Product", 10.0, 5);
            Item item2 = new Item("CODE002", "Same Product", 10.0, 5);

            assertThat(item1.getCode()).isNotEqualTo(item2.getCode());
            assertThat(item1.getName()).isEqualTo(item2.getName());
        }

        @Test
        @DisplayName("Should handle items with same code but different properties")
        void shouldHandleItemsWithSameCodeButDifferentProperties() {
            Item item1 = new Item("SAME001", "Product A", 10.0, 5);
            Item item2 = new Item("SAME001", "Product B", 20.0, 10);

            assertThat(item1.getCode()).isEqualTo(item2.getCode());
            assertThat(item1.getName()).isNotEqualTo(item2.getName());
            assertThat(item1.getPrice()).isNotEqualTo(item2.getPrice());
            assertThat(item1.getRestockLevel()).isNotEqualTo(item2.getRestockLevel());
        }
    }

    @Nested
    @DisplayName("Item ToString Tests")
    class ItemToStringTests {

        @Test
        @DisplayName("toString should contain all item properties")
        void toStringShouldContainAllItemProperties() {
            Item item = new Item("ITEM001", "Test Product", 19.99, 10);
            String result = item.toString();

            assertThat(result).contains("ITEM001");
            assertThat(result).contains("Test Product");
            assertThat(result).contains("19.99");
            assertThat(result).contains("10");
        }

        @Test
        @DisplayName("toString should handle null values gracefully")
        void toStringShouldHandleNullValuesGracefully() {
            Item item = new Item(null, null, 19.99, 10);
            String result = item.toString();

            assertThat(result).isNotNull();
            assertThat(result).contains("null");
        }

        @Test
        @DisplayName("toString should be consistent")
        void toStringShouldBeConsistent() {
            Item item = new Item("ITEM001", "Test Product", 19.99, 10);

            String result1 = item.toString();
            String result2 = item.toString();

            assertThat(result1).isEqualTo(result2);
        }

        @Test
        @DisplayName("toString should follow expected format")
        void toStringShouldFollowExpectedFormat() {
            Item item = new Item("ITEM001", "Test Product", 19.99, 10);
            String result = item.toString();

            assertThat(result).startsWith("Item{");
            assertThat(result).endsWith("}");
            assertThat(result).contains("code=");
            assertThat(result).contains("name=");
            assertThat(result).contains("price=");
            assertThat(result).contains("restockLevel=");
        }
    }

    @Nested
    @DisplayName("Item Edge Case Tests")
    class ItemEdgeCaseTests {

        @Test
        @DisplayName("Should handle special characters in code")
        void shouldHandleSpecialCharactersInCode() {
            Item item = new Item("ITEM-001_SPECIAL@#$", "Product", 10.0, 5);

            assertThat(item.getCode()).isEqualTo("ITEM-001_SPECIAL@#$");
        }

        @Test
        @DisplayName("Should handle unicode characters in name")
        void shouldHandleUnicodeCharactersInName() {
            Item item = new Item("ITEM001", "产品名称", 10.0, 5);

            assertThat(item.getName()).isEqualTo("产品名称");
        }

        @Test
        @DisplayName("Should handle very long item codes")
        void shouldHandleVeryLongItemCodes() {
            String longCode = "ITEM" + "0".repeat(1000);
            Item item = new Item(longCode, "Product", 10.0, 5);

            assertThat(item.getCode()).isEqualTo(longCode);
            assertThat(item.getCode()).hasSize(1004);
        }

        @Test
        @DisplayName("Should handle very long item names")
        void shouldHandleVeryLongItemNames() {
            String longName = "Product " + "Name ".repeat(500);
            Item item = new Item("ITEM001", longName, 10.0, 5);

            assertThat(item.getName()).isEqualTo(longName);
        }

        @Test
        @DisplayName("Should handle floating point precision")
        void shouldHandleFloatingPointPrecision() {
            Item item = new Item("ITEM001", "Product", 0.1 + 0.2, 5);

            assertThat(item.getPrice()).isCloseTo(0.3, within(0.0001));
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle infinity prices")
        void shouldHandleInfinityPrices() {
            Item positiveInfinity = new Item("INF001", "Infinite", Double.POSITIVE_INFINITY, 5);
            Item negativeInfinity = new Item("INF002", "Negative Infinite", Double.NEGATIVE_INFINITY, 5);

            assertThat(positiveInfinity.getPrice()).isEqualTo(Double.POSITIVE_INFINITY);
            assertThat(negativeInfinity.getPrice()).isEqualTo(Double.NEGATIVE_INFINITY);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle NaN prices")
        void shouldHandleNaNPrices() {
            Item item = new Item("NAN001", "Not a Number", Double.NaN, 5);

            assertThat(item.getPrice()).isNaN();
        }
    }

    @Nested
    @DisplayName("Item Type Safety Tests")
    class ItemTypeSafetyTests {

        @Test
        @DisplayName("Should maintain type safety for code")
        void shouldMaintainTypeSafetyForCode() {
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            assertThat(item.getCode()).isInstanceOf(String.class);
        }

        @Test
        @DisplayName("Should maintain type safety for name")
        void shouldMaintainTypeSafetyForName() {
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            assertThat(item.getName()).isInstanceOf(String.class);
        }

        @Test
        @DisplayName("Should maintain type safety for price")
        void shouldMaintainTypeSafetyForPrice() {
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            assertThat(item.getPrice()).isInstanceOf(Double.class);
        }

        @Test
        @DisplayName("Should maintain type safety for restock level")
        void shouldMaintainTypeSafetyForRestockLevel() {
            Item item = new Item("ITEM001", "Product", 10.0, 5);

            assertThat(item.getRestockLevel()).isInstanceOf(Integer.class);
        }
    }
}
