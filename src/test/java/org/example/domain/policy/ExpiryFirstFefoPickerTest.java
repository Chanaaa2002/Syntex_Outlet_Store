package org.example.domain.policy;

import org.example.domain.model.Batch;
import org.junit.jupiter.api.BeforeEach;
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

@DisplayName("ExpiryFirstFefoPicker Policy Tests")
class ExpiryFirstFefoPickerTest {

    private ExpiryFirstFefoPicker fefoPicker;

    @BeforeEach
    void setUp() {
        fefoPicker = new ExpiryFirstFefoPicker();
    }

    @Nested
    @DisplayName("Basic FEFO Logic Tests")
    class BasicFefoLogicTests {

        @Test
        @DisplayName("Should pick batches in expiry order (earliest first)")
        void shouldPickBatchesInExpiryOrder() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 50, today.plusDays(10)); // Expires earliest
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(30)); // Expires latest
            Batch batch3 = new Batch(3L, "ITEM001", today, 100, 40, today.plusDays(20)); // Expires middle

            List<Batch> availableBatches = Arrays.asList(batch2, batch1, batch3); // Unsorted order

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 100);

            // Then
            assertThat(selectedBatches).hasSize(3);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // Earliest expiry
            assertThat(selectedBatches.get(1).getId()).isEqualTo(3L); // Middle expiry
            assertThat(selectedBatches.get(2).getId()).isEqualTo(2L); // Latest expiry
        }

        @Test
        @DisplayName("Should select exact quantity needed")
        void shouldSelectExactQuantityNeeded() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 30, today.plusDays(10));
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 50, today.plusDays(20));

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When - Request exactly what first batch has
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 30);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should select multiple batches when needed")
        void shouldSelectMultipleBatchesWhenNeeded() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 20, today.plusDays(10));
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(20));

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When - Request more than first batch has
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 40);

            // Then
            assertThat(selectedBatches).hasSize(2);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // First batch (20 qty)
            assertThat(selectedBatches.get(1).getId()).isEqualTo(2L); // Second batch (30 qty)
        }

        @Test
        @DisplayName("Should stop when sufficient quantity reached")
        void shouldStopWhenSufficientQuantityReached() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 25, today.plusDays(10));
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(20));
            Batch batch3 = new Batch(3L, "ITEM001", today, 100, 40, today.plusDays(30));

            List<Batch> availableBatches = Arrays.asList(batch1, batch2, batch3);

            // When - Request quantity that can be satisfied by first two batches
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 50);

            // Then
            assertThat(selectedBatches).hasSize(2);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L);
            assertThat(selectedBatches.get(1).getId()).isEqualTo(2L);
            assertThat(selectedBatches).noneMatch(b -> b.getId() == 3L);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle empty batch list")
        void shouldHandleEmptyBatchList() {
            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(Collections.emptyList(), 10);

            // Then
            assertThat(selectedBatches).isEmpty();
        }

        @Test
        @DisplayName("Should handle zero required quantity")
        void shouldHandleZeroRequiredQuantity() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch = new Batch(1L, "ITEM001", today, 100, 50, today.plusDays(10));

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(Arrays.asList(batch), 0);

            // Then
            assertThat(selectedBatches).isEmpty();
        }

        @Test
        @DisplayName("Should handle negative required quantity")
        void shouldHandleNegativeRequiredQuantity() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch = new Batch(1L, "ITEM001", today, 100, 50, today.plusDays(10));

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(Arrays.asList(batch), -10);

            // Then
            assertThat(selectedBatches).isEmpty();
        }

        @Test
        @DisplayName("Should filter out batches with zero available quantity")
        void shouldFilterOutBatchesWithZeroAvailableQuantity() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 0, today.plusDays(10)); // No available qty
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(20)); // Available qty

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 20);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should filter out batches with negative available quantity")
        void shouldFilterOutBatchesWithNegativeAvailableQuantity() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, -5, today.plusDays(10)); // Negative qty
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(20)); // Positive qty

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 20);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should handle batches with null expiry dates")
        void shouldHandleBatchesWithNullExpiryDates() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 20, today.plusDays(10)); // Has expiry
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, null); // No expiry (should be last)

            List<Batch> availableBatches = Arrays.asList(batch2, batch1); // Unsorted

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 40);

            // Then
            assertThat(selectedBatches).hasSize(2);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // Batch with expiry comes first
            assertThat(selectedBatches.get(1).getId()).isEqualTo(2L); // Batch with null expiry comes last
        }

        @Test
        @DisplayName("Should handle all batches having null expiry dates")
        void shouldHandleAllBatchesHavingNullExpiryDates() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 20, null);
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, null);

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 40);

            // Then
            assertThat(selectedBatches).hasSize(2);
            // Order should be maintained since all have same priority (null expiry)
        }

        @Test
        @DisplayName("Should handle batches with same expiry date")
        void shouldHandleBatchesWithSameExpiryDate() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            LocalDate sameExpiry = today.plusDays(10);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 20, sameExpiry);
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 30, sameExpiry);

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 40);

            // Then
            assertThat(selectedBatches).hasSize(2);
            // Both should be selected since they have same priority
        }
    }

    @Nested
    @DisplayName("Quantity Calculation Tests")
    class QuantityCalculationTests {

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 50, 100, 1000})
        @DisplayName("Should handle various required quantities")
        void shouldHandleVariousRequiredQuantities(int requiredQuantity) {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch largeBatch = new Batch(1L, "ITEM001", today, 2000, 2000, today.plusDays(10));

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(Arrays.asList(largeBatch), requiredQuantity);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should handle insufficient total quantity")
        void shouldHandleInsufficientTotalQuantity() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 20, today.plusDays(10));
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 15, today.plusDays(20));

            List<Batch> availableBatches = Arrays.asList(batch1, batch2);

            // When - Request more than total available (35)
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 100);

            // Then
            assertThat(selectedBatches).hasSize(2); // All available batches selected
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L);
            assertThat(selectedBatches.get(1).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should handle very large quantities")
        void shouldHandleVeryLargeQuantities() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch = new Batch(1L, "ITEM001", today, Integer.MAX_VALUE, Integer.MAX_VALUE, today.plusDays(10));

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(Arrays.asList(batch), Integer.MAX_VALUE);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should prioritize expired batches over fresh ones")
        void shouldPrioritizeExpiredBatchesOverFreshOnes() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch expiredBatch = new Batch(1L, "ITEM001", today.minusDays(10), 100, 30, today.minusDays(1)); // Expired
            Batch freshBatch = new Batch(2L, "ITEM001", today, 100, 50, today.plusDays(30)); // Fresh

            List<Batch> availableBatches = Arrays.asList(freshBatch, expiredBatch); // Fresh batch first

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 40);

            // Then
            assertThat(selectedBatches).hasSize(2);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // Expired batch selected first
            assertThat(selectedBatches.get(1).getId()).isEqualTo(2L); // Fresh batch selected second
        }

        @Test
        @DisplayName("Should handle batches expiring today")
        void shouldHandleBatchesExpiringToday() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch expiringToday = new Batch(1L, "ITEM001", today, 100, 25, today);
            Batch expiringTomorrow = new Batch(2L, "ITEM001", today, 100, 30, today.plusDays(1));

            List<Batch> availableBatches = Arrays.asList(expiringTomorrow, expiringToday);

            // When
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 20);

            // Then
            assertThat(selectedBatches).hasSize(1);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // Batch expiring today selected first
        }

        @Test
        @DisplayName("Should handle complex multi-batch scenario")
        void shouldHandleComplexMultiBatchScenario() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 15, today.plusDays(5));   // Earliest expiry
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 0, today.plusDays(3));    // Earlier but no qty
            Batch batch3 = new Batch(3L, "ITEM001", today, 100, 20, today.plusDays(10));  // Middle expiry
            Batch batch4 = new Batch(4L, "ITEM001", today, 100, 25, today.plusDays(20));  // Latest expiry
            Batch batch5 = new Batch(5L, "ITEM001", today, 100, 10, null);                // No expiry

            List<Batch> availableBatches = Arrays.asList(batch4, batch2, batch1, batch5, batch3);

            // When - Request quantity that requires multiple batches
            List<Batch> selectedBatches = fefoPicker.pickBatches(availableBatches, 45);

            // Then
            assertThat(selectedBatches).hasSize(3);
            assertThat(selectedBatches.get(0).getId()).isEqualTo(1L); // 15 qty, expires day 5
            assertThat(selectedBatches.get(1).getId()).isEqualTo(3L); // 20 qty, expires day 10
            assertThat(selectedBatches.get(2).getId()).isEqualTo(4L); // 25 qty, expires day 20
            // batch2 filtered out (0 qty), batch5 not needed (null expiry comes last)
        }
    }

    @Nested
    @DisplayName("Implementation Details Tests")
    class ImplementationDetailsTests {

        @Test
        @DisplayName("Should return new list instance")
        void shouldReturnNewListInstance() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch = new Batch(1L, "ITEM001", today, 100, 50, today.plusDays(10));
            List<Batch> availableBatches = Arrays.asList(batch);

            // When
            List<Batch> selectedBatches1 = fefoPicker.pickBatches(availableBatches, 20);
            List<Batch> selectedBatches2 = fefoPicker.pickBatches(availableBatches, 20);

            // Then
            assertThat(selectedBatches1).isNotSameAs(selectedBatches2);
            assertThat(selectedBatches1).isNotSameAs(availableBatches);
        }

        @Test
        @DisplayName("Should not modify input list")
        void shouldNotModifyInputList() {
            // Given
            LocalDate today = LocalDate.of(2025, 9, 25);
            Batch batch1 = new Batch(1L, "ITEM001", today, 100, 30, today.plusDays(20));
            Batch batch2 = new Batch(2L, "ITEM001", today, 100, 20, today.plusDays(10));

            List<Batch> originalOrder = Arrays.asList(batch1, batch2);

            // When
            fefoPicker.pickBatches(originalOrder, 40);

            // Then
            assertThat(originalOrder.get(0).getId()).isEqualTo(1L); // Original order preserved
            assertThat(originalOrder.get(1).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should handle null input gracefully")
        void shouldHandleNullInputGracefully() {
            // When & Then
            assertThatThrownBy(() -> fefoPicker.pickBatches(null, 10))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
