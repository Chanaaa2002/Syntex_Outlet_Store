package org.example.application.usecase;

import org.example.application.ports.out.DiscountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("DiscountService Tests")
class DiscountServiceTest {

    @Test
    @DisplayName("Should set valid batch discount")
    void shouldSetValidBatchDiscount() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        service.setForBatch(1L, 15.0);

        assertThat(repository.getBatchDiscount(1L)).isEqualTo(15.0);
    }

    @Test
    @DisplayName("Should allow zero percent discount")
    void shouldAllowZeroPercentDiscount() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        service.setForBatch(1L, 0.0);

        assertThat(repository.getBatchDiscount(1L)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Should allow hundred percent discount")
    void shouldAllowHundredPercentDiscount() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        service.setForBatch(1L, 100.0);

        assertThat(repository.getBatchDiscount(1L)).isEqualTo(100.0);
    }

    @Test
    @DisplayName("Should reject negative discount")
    void shouldRejectNegativeDiscount() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        assertThatThrownBy(() -> service.setForBatch(1L, -1.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("0..100");

        assertThat(repository.getBatchDiscount(1L)).isNull();
    }

    @Test
    @DisplayName("Should reject discount above hundred")
    void shouldRejectDiscountAboveHundred() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        assertThatThrownBy(() -> service.setForBatch(1L, 101.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("0..100");

        assertThat(repository.getBatchDiscount(1L)).isNull();
    }

    @Test
    @DisplayName("Should reject invalid batch id")
    void shouldRejectInvalidBatchId() {
        FakeDiscountRepository repository = new FakeDiscountRepository();
        DiscountService service = new DiscountService(repository);

        assertThatThrownBy(() -> service.setForBatch(0L, 10.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Batch ID must be positive");
    }

    @Test
    @DisplayName("Should reject null discount repository")
    void shouldRejectNullDiscountRepository() {
        assertThatThrownBy(() -> new DiscountService(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("DiscountRepository cannot be null");
    }

    static class FakeDiscountRepository implements DiscountRepository {

        private final Map<Long, Double> discounts = new HashMap<>();

        @Override
        public Double getBatchDiscount(Long batchId) {
            return discounts.get(batchId);
        }

        @Override
        public void setBatchDiscount(Long batchId, Double discountPercentage) {
            discounts.put(batchId, discountPercentage);
        }

        @Override
        public void removeBatchDiscount(Long batchId) {
            discounts.remove(batchId);
        }
    }
}