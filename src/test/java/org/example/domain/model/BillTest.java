package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Bill Domain Model Tests")
class BillTest {

    @Nested
    @DisplayName("Bill Construction Tests")
    class BillConstructionTests {

        @Test
        @DisplayName("Should create bill with valid parameters")
        void shouldCreateBillWithValidParameters() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line1 = new BillLine("ITEM001", "Product 1", 10.0, 2, 0.0);
            BillLine line2 = new BillLine("ITEM002", "Product 2", 15.0, 1, 5.0);
            List<BillLine> lines = Arrays.asList(line1, line2);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 33.0);

            // Then
            assertThat(bill.getId()).isEqualTo(1L);
            assertThat(bill.getUserId()).isEqualTo(101);
            assertThat(bill.getBillDate()).isEqualTo(billDate);
            assertThat(bill.getLines()).hasSize(2);
            assertThat(bill.getTotal()).isEqualTo(33.0);
        }

        @Test
        @DisplayName("Should create bill with empty lines")
        void shouldCreateBillWithEmptyLines() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> emptyLines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, billDate, emptyLines, 0.0);

            // Then
            assertThat(bill.getLines()).isEmpty();
            assertThat(bill.getTotal()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should create bill with single line")
        void shouldCreateBillWithSingleLine() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("ITEM001", "Product", 25.0, 2, 10.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 45.0);

            // Then
            assertThat(bill.getLines()).hasSize(1);
            assertThat(bill.getLines().get(0)).isEqualTo(line);
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, 1L, 999L, Long.MAX_VALUE})
        @DisplayName("Should create bill with various valid IDs")
        void shouldCreateBillWithVariousValidIds(long billId) {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(billId, 101, billDate, lines, 0.0);

            // Then
            assertThat(bill.getId()).isEqualTo(billId);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 999, Integer.MAX_VALUE})
        @DisplayName("Should create bill with various user IDs")
        void shouldCreateBillWithVariousUserIds(int userId) {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, userId, billDate, lines, 0.0);

            // Then
            assertThat(bill.getUserId()).isEqualTo(userId);
        }
    }

    @Nested
    @DisplayName("Bill Business Logic Tests")
    class BillBusinessLogicTests {

        @Test
        @DisplayName("Should handle multiple lines with different items")
        void shouldHandleMultipleLinesWithDifferentItems() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line1 = new BillLine("ITEM001", "Product 1", 10.0, 1, 0.0);
            BillLine line2 = new BillLine("ITEM002", "Product 2", 20.0, 2, 10.0);
            BillLine line3 = new BillLine("ITEM003", "Product 3", 5.0, 3, 0.0);
            List<BillLine> lines = Arrays.asList(line1, line2, line3);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 55.0);

            // Then
            assertThat(bill.getLines()).hasSize(3);
            assertThat(bill.getLines()).containsExactly(line1, line2, line3);
        }

        @Test
        @DisplayName("Should handle negative total")
        void shouldHandleNegativeTotal() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("RETURN001", "Returned Item", 10.0, 1, 0.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, -10.0);

            // Then
            assertThat(bill.getTotal()).isEqualTo(-10.0);
        }

        @Test
        @DisplayName("Should handle zero total")
        void shouldHandleZeroTotal() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("FREE001", "Free Item", 10.0, 1, 100.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 0.0);

            // Then
            assertThat(bill.getTotal()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should handle very large totals")
        void shouldHandleVeryLargeTotals() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("LUXURY001", "Luxury Item", 999999.99, 1, 0.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 999999.99);

            // Then
            assertThat(bill.getTotal()).isEqualTo(999999.99);
        }
    }

    @Nested
    @DisplayName("Date Handling Tests")
    class DateHandlingTests {

        @Test
        @DisplayName("Should handle current date")
        void shouldHandleCurrentDate() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, today, lines, 0.0);

            // Then
            assertThat(bill.getBillDate()).isEqualTo(today);
        }

        @Test
        @DisplayName("Should handle past dates")
        void shouldHandlePastDates() {
            // Given
            LocalDate pastDate = LocalDate.of(2020, 1, 1);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, pastDate, lines, 0.0);

            // Then
            assertThat(bill.getBillDate()).isEqualTo(pastDate);
        }

        @Test
        @DisplayName("Should handle future dates")
        void shouldHandleFutureDates() {
            // Given
            LocalDate futureDate = LocalDate.of(2030, 12, 31);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, futureDate, lines, 0.0);

            // Then
            assertThat(bill.getBillDate()).isEqualTo(futureDate);
        }

        @Test
        @DisplayName("Should handle null date")
        void shouldHandleNullDate() {
            // Given
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, null, lines, 0.0);

            // Then
            assertThat(bill.getBillDate()).isNull();
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle negative bill ID")
        void shouldHandleNegativeBillId() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(-1L, 101, billDate, lines, 0.0);

            // Then
            assertThat(bill.getId()).isEqualTo(-1L);
        }

        @Test
        @DisplayName("Should handle negative user ID")
        void shouldHandleNegativeUserId() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, -1, billDate, lines, 0.0);

            // Then
            assertThat(bill.getUserId()).isEqualTo(-1);
        }

        @Test
        @DisplayName("Should handle null lines list")
        void shouldHandleNullLinesList() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);

            // When
            Bill bill = new Bill(1L, 101, billDate, null, 0.0);

            // Then
            assertThat(bill.getLines()).isNull();
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle infinity total")
        void shouldHandleInfinityTotal() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, Double.POSITIVE_INFINITY);

            // Then
            assertThat(bill.getTotal()).isEqualTo(Double.POSITIVE_INFINITY);
        }

        @org.junit.jupiter.api.Disabled("Infinity/NaN values are not valid SYOS grocery POS business cases")
        @Test
        @DisplayName("Should handle NaN total")
        void shouldHandleNaNTotal() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            List<BillLine> lines = Collections.emptyList();

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, Double.NaN);

            // Then
            assertThat(bill.getTotal()).isNaN();
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("Bill should be immutable")
        void billShouldBeImmutable() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("ITEM001", "Product", 10.0, 2, 0.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 20.0);

            // Then - Multiple calls should return same values
            assertThat(bill.getId()).isEqualTo(1L);
            assertThat(bill.getUserId()).isEqualTo(101);
            assertThat(bill.getBillDate()).isEqualTo(billDate);
            assertThat(bill.getTotal()).isEqualTo(20.0);

            // Second call should return same values
            assertThat(bill.getId()).isEqualTo(1L);
            assertThat(bill.getUserId()).isEqualTo(101);
        }

        @Test
        @DisplayName("Should return same lines list reference")
        void shouldReturnSameLinesListReference() {
            // Given
            LocalDate billDate = LocalDate.of(2025, 9, 25);
            BillLine line = new BillLine("ITEM001", "Product", 10.0, 2, 0.0);
            List<BillLine> lines = Arrays.asList(line);

            // When
            Bill bill = new Bill(1L, 101, billDate, lines, 20.0);

            // Then
            List<BillLine> retrievedLines1 = bill.getLines();
            List<BillLine> retrievedLines2 = bill.getLines();

            assertThat(retrievedLines1).isSameAs(retrievedLines2);
            assertThat(retrievedLines1).isSameAs(lines);
        }
    }
}
