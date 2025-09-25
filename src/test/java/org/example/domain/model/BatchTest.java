package org.example.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Batch Domain Model Tests")
class BatchTest {

    @Nested
    @DisplayName("Batch Construction Tests")
    class BatchConstructionTests {

        @Test
        @DisplayName("Should create batch with valid parameters")
        void shouldCreateBatchWithValidParameters() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);

            assertThat(batch.getId()).isEqualTo(1L);
            assertThat(batch.getItemCode()).isEqualTo("ITEM001");
            assertThat(batch.getPurchasedOn()).isEqualTo(purchaseDate);
            assertThat(batch.getQtyInitial()).isEqualTo(100);
            assertThat(batch.getQtyAvailable()).isEqualTo(80);
            assertThat(batch.getExpiresOn()).isEqualTo(expiryDate);
        }

        @Test
        @DisplayName("Should create batch with same purchase and expiry dates")
        void shouldCreateBatchWithSamePurchaseAndExpiryDates() {
            LocalDate sameDate = LocalDate.of(2025, 9, 25);

            Batch batch = new Batch(1L, "ITEM001", sameDate, 50, 50, sameDate);

            assertThat(batch.getPurchasedOn()).isEqualTo(batch.getExpiresOn());
        }

        @Test
        @DisplayName("Should create batch with expiry before purchase date")
        void shouldCreateBatchWithExpiryBeforePurchaseDate() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 25);
            LocalDate expiryDate = LocalDate.of(2025, 9, 24);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 50, 50, expiryDate);

            assertThat(batch.getExpiresOn()).isBefore(batch.getPurchasedOn());
        }

        @Test
        @DisplayName("Should create batch with zero quantities")
        void shouldCreateBatchWithZeroQuantities() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 0, 0, expiryDate);

            assertThat(batch.getQtyInitial()).isEqualTo(0);
            assertThat(batch.getQtyAvailable()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should create batch with available quantity greater than initial")
        void shouldCreateBatchWithAvailableQuantityGreaterThanInitial() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 50, 75, expiryDate);

            assertThat(batch.getQtyAvailable()).isGreaterThan(batch.getQtyInitial());
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, 1L, 100L, 999999L, Long.MAX_VALUE})
        @DisplayName("Should create batch with various valid IDs")
        void shouldCreateBatchWithVariousValidIds(long id) {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(id, "ITEM001", purchaseDate, 100, 80, expiryDate);

            assertThat(batch.getId()).isEqualTo(id);
        }

        @Test
        @DisplayName("Should create batch with negative quantities")
        void shouldCreateBatchWithNegativeQuantities() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, -10, -5, expiryDate);

            assertThat(batch.getQtyInitial()).isEqualTo(-10);
            assertThat(batch.getQtyAvailable()).isEqualTo(-5);
        }
    }

    @Nested
    @DisplayName("WithQtyAvailable Method Tests")
    class WithQtyAvailableMethodTests {

        @Test
        @DisplayName("Should create new batch with updated available quantity")
        void shouldCreateNewBatchWithUpdatedAvailableQuantity() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch original = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);
            Batch updated = original.withQtyAvailable(60);

            assertThat(updated.getQtyAvailable()).isEqualTo(60);
            assertThat(original.getQtyAvailable()).isEqualTo(80); // Original unchanged

            // Other fields should remain the same
            assertThat(updated.getId()).isEqualTo(original.getId());
            assertThat(updated.getItemCode()).isEqualTo(original.getItemCode());
            assertThat(updated.getPurchasedOn()).isEqualTo(original.getPurchasedOn());
            assertThat(updated.getQtyInitial()).isEqualTo(original.getQtyInitial());
            assertThat(updated.getExpiresOn()).isEqualTo(original.getExpiresOn());
        }

        @Test
        @DisplayName("Should create different object instances")
        void shouldCreateDifferentObjectInstances() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch original = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);
            Batch updated = original.withQtyAvailable(80); // Same quantity

            assertThat(updated).isNotSameAs(original);
            assertThat(updated.getQtyAvailable()).isEqualTo(original.getQtyAvailable());
        }

        @Test
        @DisplayName("Should handle zero quantity update")
        void shouldHandleZeroQuantityUpdate() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch original = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);
            Batch depleted = original.withQtyAvailable(0);

            assertThat(depleted.getQtyAvailable()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should handle negative quantity update")
        void shouldHandleNegativeQuantityUpdate() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch original = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);
            Batch negative = original.withQtyAvailable(-10);

            assertThat(negative.getQtyAvailable()).isEqualTo(-10);
        }

        @Test
        @DisplayName("Should handle quantity greater than initial")
        void shouldHandleQuantityGreaterThanInitial() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch original = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);
            Batch increased = original.withQtyAvailable(150);

            assertThat(increased.getQtyAvailable()).isEqualTo(150);
            assertThat(increased.getQtyAvailable()).isGreaterThan(increased.getQtyInitial());
        }
    }

    @Nested
    @DisplayName("Date Handling Tests")
    class DateHandlingTests {

        @Test
        @DisplayName("Should handle far future dates")
        void shouldHandleFarFutureDates() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate farFuture = LocalDate.of(2999, 12, 31);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, farFuture);

            assertThat(batch.getExpiresOn()).isEqualTo(farFuture);
        }

        @Test
        @DisplayName("Should handle far past dates")
        void shouldHandleFarPastDates() {
            LocalDate farPast = LocalDate.of(1900, 1, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", farPast, 100, 80, expiryDate);

            assertThat(batch.getPurchasedOn()).isEqualTo(farPast);
        }

        @Test
        @DisplayName("Should handle null dates gracefully")
        void shouldHandleNullDatesGracefully() {
            Batch batch = new Batch(1L, "ITEM001", null, 100, 80, null);

            assertThat(batch.getPurchasedOn()).isNull();
            assertThat(batch.getExpiresOn()).isNull();
        }

        @Test
        @DisplayName("Should handle leap year dates")
        void shouldHandleLeapYearDates() {
            LocalDate leapDay = LocalDate.of(2024, 2, 29);

            Batch batch = new Batch(1L, "ITEM001", leapDay, 100, 80, leapDay.plusDays(90));

            assertThat(batch.getPurchasedOn()).isEqualTo(leapDay);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should track quantity consumption correctly")
        void shouldTrackQuantityConsumptionCorrectly() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);

            int consumed = batch.getQtyInitial() - batch.getQtyAvailable();
            assertThat(consumed).isEqualTo(20);
        }

        @Test
        @DisplayName("Should identify expired batches")
        void shouldIdentifyExpiredBatches() {
            LocalDate purchaseDate = LocalDate.of(2025, 8, 1);
            LocalDate expiredDate = LocalDate.of(2025, 9, 1);
            LocalDate today = LocalDate.of(2025, 9, 25);

            Batch expiredBatch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiredDate);

            assertThat(expiredBatch.getExpiresOn()).isBefore(today);
        }

        @Test
        @DisplayName("Should identify fresh batches")
        void shouldIdentifyFreshBatches() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate futureDate = LocalDate.of(2025, 12, 1);
            LocalDate today = LocalDate.of(2025, 9, 25);

            Batch freshBatch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, futureDate);

            assertThat(freshBatch.getExpiresOn()).isAfter(today);
        }

        @Test
        @DisplayName("Should handle batch with same item code")
        void shouldHandleBatchWithSameItemCode() {
            LocalDate date = LocalDate.of(2025, 9, 1);

            Batch batch1 = new Batch(1L, "ITEM001", date, 100, 80, date.plusDays(90));
            Batch batch2 = new Batch(2L, "ITEM001", date, 50, 30, date.plusDays(60));

            assertThat(batch1.getItemCode()).isEqualTo(batch2.getItemCode());
            assertThat(batch1.getId()).isNotEqualTo(batch2.getId());
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle very large quantities")
        void shouldHandleVeryLargeQuantities() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "BULK001", purchaseDate, Integer.MAX_VALUE, Integer.MAX_VALUE - 1000, expiryDate);

            assertThat(batch.getQtyInitial()).isEqualTo(Integer.MAX_VALUE);
            assertThat(batch.getQtyAvailable()).isEqualTo(Integer.MAX_VALUE - 1000);
        }

        @Test
        @DisplayName("Should handle null or empty item codes")
        void shouldHandleNullOrEmptyItemCodes() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch nullCodeBatch = new Batch(1L, null, purchaseDate, 100, 80, expiryDate);
            Batch emptyCodeBatch = new Batch(2L, "", purchaseDate, 100, 80, expiryDate);

            assertThat(nullCodeBatch.getItemCode()).isNull();
            assertThat(emptyCodeBatch.getItemCode()).isEmpty();
        }

        @Test
        @DisplayName("Should handle special characters in item code")
        void shouldHandleSpecialCharactersInItemCode() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM-001_SPECIAL@#$", purchaseDate, 100, 80, expiryDate);

            assertThat(batch.getItemCode()).isEqualTo("ITEM-001_SPECIAL@#$");
        }

        @Test
        @DisplayName("Should handle negative batch IDs")
        void shouldHandleNegativeBatchIds() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(-1L, "ITEM001", purchaseDate, 100, 80, expiryDate);

            assertThat(batch.getId()).isEqualTo(-1L);
        }
    }

    @Nested
    @DisplayName("Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("Batch should be immutable except through withQtyAvailable")
        void batchShouldBeImmutableExceptThroughWithQtyAvailable() {
            LocalDate purchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate expiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", purchaseDate, 100, 80, expiryDate);

            // All getters should return consistent values
            assertThat(batch.getId()).isEqualTo(1L);
            assertThat(batch.getItemCode()).isEqualTo("ITEM001");
            assertThat(batch.getPurchasedOn()).isEqualTo(purchaseDate);
            assertThat(batch.getQtyInitial()).isEqualTo(100);
            assertThat(batch.getQtyAvailable()).isEqualTo(80);
            assertThat(batch.getExpiresOn()).isEqualTo(expiryDate);

            // Values should not change after multiple calls
            batch.getId();
            batch.getQtyAvailable();

            assertThat(batch.getQtyAvailable()).isEqualTo(80);
        }

        @Test
        @DisplayName("Date objects should be immutable")
        void dateObjectsShouldBeImmutable() {
            LocalDate originalPurchaseDate = LocalDate.of(2025, 9, 1);
            LocalDate originalExpiryDate = LocalDate.of(2025, 12, 1);

            Batch batch = new Batch(1L, "ITEM001", originalPurchaseDate, 100, 80, originalExpiryDate);

            LocalDate retrievedPurchaseDate = batch.getPurchasedOn();
            LocalDate retrievedExpiryDate = batch.getExpiresOn();

            assertThat(retrievedPurchaseDate).isEqualTo(originalPurchaseDate);
            assertThat(retrievedExpiryDate).isEqualTo(originalExpiryDate);

            // LocalDate is immutable, so this should be safe
            assertThat(retrievedPurchaseDate.plusDays(1)).isNotEqualTo(batch.getPurchasedOn());
        }
    }
}
