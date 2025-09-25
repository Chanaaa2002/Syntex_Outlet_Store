package org.example.domain.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Role Enum Tests")
class RoleTest {

    @Test
    @DisplayName("Should have exactly three roles")
    void shouldHaveThreeRoles() {
        assertThat(Role.values()).hasSize(3);
    }

    @Test
    @DisplayName("Should contain MANAGER role")
    void shouldContainManagerRole() {
        assertThat(Role.valueOf("MANAGER")).isEqualTo(Role.MANAGER);
    }

    @Test
    @DisplayName("Should contain CUSTOMER role")
    void shouldContainCustomerRole() {
        assertThat(Role.valueOf("CUSTOMER")).isEqualTo(Role.CUSTOMER);
    }

    @Test
    @DisplayName("Should contain CASHIER role")
    void shouldContainCashierRole() {
        assertThat(Role.valueOf("CASHIER")).isEqualTo(Role.CASHIER);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    @DisplayName("Each role should have a valid string representation")
    void eachRoleShouldHaveValidStringRepresentation(Role role) {
        assertThat(role.name()).isNotBlank();
        assertThat(role.toString()).isNotBlank();
    }

    @Test
    @DisplayName("Should throw exception for invalid role")
    void shouldThrowExceptionForInvalidRole() {
        assertThatThrownBy(() -> Role.valueOf("INVALID_ROLE"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Role values should be in expected order")
    void roleValuesShouldBeInExpectedOrder() {
        Role[] roles = Role.values();
        assertThat(roles[0]).isEqualTo(Role.MANAGER);
        assertThat(roles[1]).isEqualTo(Role.CUSTOMER);
        assertThat(roles[2]).isEqualTo(Role.CASHIER);
    }

    @Test
    @DisplayName("Role ordinals should be consistent")
    void roleOrdinalsShouldBeConsistent() {
        assertThat(Role.MANAGER.ordinal()).isEqualTo(0);
        assertThat(Role.CUSTOMER.ordinal()).isEqualTo(1);
        assertThat(Role.CASHIER.ordinal()).isEqualTo(2);
    }

    @Test
    @DisplayName("Role equality should work correctly")
    void roleEqualityShouldWorkCorrectly() {
        assertThat(Role.MANAGER).isEqualTo(Role.MANAGER);
        assertThat(Role.CUSTOMER).isEqualTo(Role.CUSTOMER);
        assertThat(Role.CASHIER).isEqualTo(Role.CASHIER);

        assertThat(Role.MANAGER).isNotEqualTo(Role.CUSTOMER);
        assertThat(Role.CUSTOMER).isNotEqualTo(Role.CASHIER);
        assertThat(Role.CASHIER).isNotEqualTo(Role.MANAGER);
    }

    @Test
    @DisplayName("Role comparison should work correctly")
    void roleComparisonShouldWorkCorrectly() {
        assertThat(Role.MANAGER.compareTo(Role.CUSTOMER)).isLessThan(0);
        assertThat(Role.CUSTOMER.compareTo(Role.CASHIER)).isLessThan(0);
        assertThat(Role.CASHIER.compareTo(Role.MANAGER)).isGreaterThan(0);
        assertThat(Role.MANAGER.compareTo(Role.MANAGER)).isEqualTo(0);
    }
}
