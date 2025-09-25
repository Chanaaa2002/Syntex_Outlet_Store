package org.example.domain.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("StockLocation Enum Tests")
class StockLocationTest {

    @Test
    @DisplayName("Should have exactly three stock locations")
    void shouldHaveThreeStockLocations() {
        assertThat(StockLocation.values()).hasSize(3);
    }

    @Test
    @DisplayName("Should contain MAIN_STORE location")
    void shouldContainMainStoreLocation() {
        assertThat(StockLocation.valueOf("MAIN_STORE")).isEqualTo(StockLocation.MAIN_STORE);
    }

    @Test
    @DisplayName("Should contain SHELF location")
    void shouldContainShelfLocation() {
        assertThat(StockLocation.valueOf("SHELF")).isEqualTo(StockLocation.SHELF);
    }

    @Test
    @DisplayName("Should contain WEBSITE location")
    void shouldContainWebsiteLocation() {
        assertThat(StockLocation.valueOf("WEBSITE")).isEqualTo(StockLocation.WEBSITE);
    }

    @ParameterizedTest
    @EnumSource(StockLocation.class)
    @DisplayName("Each location should have a valid string representation")
    void eachLocationShouldHaveValidStringRepresentation(StockLocation location) {
        assertThat(location.name()).isNotBlank();
        assertThat(location.toString()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw exception for invalid location")
    void shouldThrowExceptionForInvalidLocation() {
        assertThatThrownBy(() -> StockLocation.valueOf("INVALID_LOCATION"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Location values should be in expected order")
    void locationValuesShouldBeInExpectedOrder() {
        StockLocation[] locations = StockLocation.values();
        assertThat(locations[0]).isEqualTo(StockLocation.MAIN_STORE);
        assertThat(locations[1]).isEqualTo(StockLocation.SHELF);
        assertThat(locations[2]).isEqualTo(StockLocation.WEBSITE);
    }

    @Test
    @DisplayName("Location ordinals should be consistent")
    void locationOrdinalsShouldBeConsistent() {
        assertThat(StockLocation.MAIN_STORE.ordinal()).isEqualTo(0);
        assertThat(StockLocation.SHELF.ordinal()).isEqualTo(1);
        assertThat(StockLocation.WEBSITE.ordinal()).isEqualTo(2);
    }

    @Test
    @DisplayName("Location equality should work correctly")
    void locationEqualityShouldWorkCorrectly() {
        assertThat(StockLocation.MAIN_STORE).isEqualTo(StockLocation.MAIN_STORE);
        assertThat(StockLocation.SHELF).isEqualTo(StockLocation.SHELF);
        assertThat(StockLocation.WEBSITE).isEqualTo(StockLocation.WEBSITE);

        assertThat(StockLocation.MAIN_STORE).isNotEqualTo(StockLocation.SHELF);
        assertThat(StockLocation.SHELF).isNotEqualTo(StockLocation.WEBSITE);
        assertThat(StockLocation.WEBSITE).isNotEqualTo(StockLocation.MAIN_STORE);
    }

    @Test
    @DisplayName("Location comparison should work correctly")
    void locationComparisonShouldWorkCorrectly() {
        assertThat(StockLocation.MAIN_STORE.compareTo(StockLocation.SHELF)).isLessThan(0);
        assertThat(StockLocation.SHELF.compareTo(StockLocation.WEBSITE)).isLessThan(0);
        assertThat(StockLocation.WEBSITE.compareTo(StockLocation.MAIN_STORE)).isGreaterThan(0);
        assertThat(StockLocation.MAIN_STORE.compareTo(StockLocation.MAIN_STORE)).isEqualTo(0);
    }

    @Test
    @DisplayName("Should handle null comparison safely")
    void shouldHandleNullComparisonSafely() {
        assertThatThrownBy(() -> StockLocation.MAIN_STORE.compareTo(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should support switch statements")
    void shouldSupportSwitchStatements() {
        for (StockLocation location : StockLocation.values()) {
            String result = switch (location) {
                case MAIN_STORE -> "Physical Store";
                case SHELF -> "Store Shelf";
                case WEBSITE -> "Online Platform";
            };
            assertThat(result).isNotBlank();
        }
    }
}
