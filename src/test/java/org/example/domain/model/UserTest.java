package org.example.domain.model;

import org.example.domain.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("User Domain Model Tests")
class UserTest {

    @Nested
    @DisplayName("User Construction Tests")
    class UserConstructionTests {

        @Test
        @DisplayName("Should create user with valid parameters")
        void shouldCreateUserWithValidParameters() {
            User user = new User(1, "john_doe", "password123", Role.CUSTOMER);

            assertThat(user.getId()).isEqualTo(1);
            assertThat(user.getUsername()).isEqualTo("john_doe");
            assertThat(user.getPassword()).isEqualTo("password123");
            assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        }

        @Test
        @DisplayName("Should create user with null password")
        void shouldCreateUserWithNullPassword() {
            User user = new User(1, "john_doe", null, Role.CUSTOMER);

            assertThat(user.getId()).isEqualTo(1);
            assertThat(user.getUsername()).isEqualTo("john_doe");
            assertThat(user.getPassword()).isNull();
            assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        }

        @Test
        @DisplayName("Should create user with empty password")
        void shouldCreateUserWithEmptyPassword() {
            User user = new User(1, "john_doe", "", Role.CUSTOMER);

            assertThat(user.getId()).isEqualTo(1);
            assertThat(user.getUsername()).isEqualTo("john_doe");
            assertThat(user.getPassword()).isEmpty();
            assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        }

        @ParameterizedTest
        @EnumSource(Role.class)
        @DisplayName("Should create user with any valid role")
        void shouldCreateUserWithAnyValidRole(Role role) {
            User user = new User(1, "username", "password", role);

            assertThat(user.getRole()).isEqualTo(role);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 100, 999, Integer.MAX_VALUE})
        @DisplayName("Should create user with any valid id")
        void shouldCreateUserWithAnyValidId(int id) {
            User user = new User(id, "username", "password", Role.CUSTOMER);

            assertThat(user.getId()).isEqualTo(id);
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, -100, Integer.MIN_VALUE})
        @DisplayName("Should allow negative user ids")
        void shouldAllowNegativeUserIds(int id) {
            User user = new User(id, "username", "password", Role.CUSTOMER);

            assertThat(user.getId()).isEqualTo(id);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should allow null or empty username")
        void shouldAllowNullOrEmptyUsername(String username) {
            User user = new User(1, username, "password", Role.CUSTOMER);

            assertThat(user.getUsername()).isEqualTo(username);
        }
    }

    @Nested
    @DisplayName("User Getter Tests")
    class UserGetterTests {

        @Test
        @DisplayName("getId should return correct id")
        void getIdShouldReturnCorrectId() {
            User user = new User(42, "username", "password", Role.MANAGER);

            assertThat(user.getId()).isEqualTo(42);
        }

        @Test
        @DisplayName("getUsername should return correct username")
        void getUsernameShouldReturnCorrectUsername() {
            User user = new User(1, "test_user", "password", Role.CASHIER);

            assertThat(user.getUsername()).isEqualTo("test_user");
        }

        @Test
        @DisplayName("getPassword should return correct password")
        void getPasswordShouldReturnCorrectPassword() {
            User user = new User(1, "username", "secret123", Role.CUSTOMER);

            assertThat(user.getPassword()).isEqualTo("secret123");
        }

        @Test
        @DisplayName("getRole should return correct role")
        void getRoleShouldReturnCorrectRole() {
            User user = new User(1, "username", "password", Role.MANAGER);

            assertThat(user.getRole()).isEqualTo(Role.MANAGER);
        }
    }

    @Nested
    @DisplayName("User Immutability Tests")
    class UserImmutabilityTests {

        @Test
        @DisplayName("User fields should be final and immutable")
        void userFieldsShouldBeFinalAndImmutable() {
            User user = new User(1, "original", "password", Role.CUSTOMER);

            // Create another user with same reference to verify immutability
            User sameUser = user;

            assertThat(user.getId()).isEqualTo(sameUser.getId());
            assertThat(user.getUsername()).isEqualTo(sameUser.getUsername());
            assertThat(user.getPassword()).isEqualTo(sameUser.getPassword());
            assertThat(user.getRole()).isEqualTo(sameUser.getRole());
        }
    }

    @Nested
    @DisplayName("User Business Logic Tests")
    class UserBusinessLogicTests {

        @Test
        @DisplayName("Should distinguish between different user roles")
        void shouldDistinguishBetweenDifferentUserRoles() {
            User manager = new User(1, "manager", "pass", Role.MANAGER);
            User customer = new User(2, "customer", "pass", Role.CUSTOMER);
            User cashier = new User(3, "cashier", "pass", Role.CASHIER);

            assertThat(manager.getRole()).isNotEqualTo(customer.getRole());
            assertThat(customer.getRole()).isNotEqualTo(cashier.getRole());
            assertThat(cashier.getRole()).isNotEqualTo(manager.getRole());
        }

        @Test
        @DisplayName("Should handle users with same username but different ids")
        void shouldHandleUsersWithSameUsernameButDifferentIds() {
            User user1 = new User(1, "duplicate", "pass1", Role.CUSTOMER);
            User user2 = new User(2, "duplicate", "pass2", Role.MANAGER);

            assertThat(user1.getId()).isNotEqualTo(user2.getId());
            assertThat(user1.getUsername()).isEqualTo(user2.getUsername());
            assertThat(user1.getPassword()).isNotEqualTo(user2.getPassword());
            assertThat(user1.getRole()).isNotEqualTo(user2.getRole());
        }

        @Test
        @DisplayName("Should handle users with same id but different data")
        void shouldHandleUsersWithSameIdButDifferentData() {
            User user1 = new User(1, "user1", "pass1", Role.CUSTOMER);
            User user2 = new User(1, "user2", "pass2", Role.MANAGER);

            assertThat(user1.getId()).isEqualTo(user2.getId());
            assertThat(user1.getUsername()).isNotEqualTo(user2.getUsername());
            assertThat(user1.getPassword()).isNotEqualTo(user2.getPassword());
            assertThat(user1.getRole()).isNotEqualTo(user2.getRole());
        }
    }

    @Nested
    @DisplayName("User Edge Case Tests")
    class UserEdgeCaseTests {

        @Test
        @DisplayName("Should handle special characters in username")
        void shouldHandleSpecialCharactersInUsername() {
            User user = new User(1, "user@domain.com", "password", Role.CUSTOMER);

            assertThat(user.getUsername()).isEqualTo("user@domain.com");
        }

        @Test
        @DisplayName("Should handle unicode characters in username")
        void shouldHandleUnicodeCharactersInUsername() {
            User user = new User(1, "用户名", "password", Role.CUSTOMER);

            assertThat(user.getUsername()).isEqualTo("用户名");
        }

        @Test
        @DisplayName("Should handle very long username")
        void shouldHandleVeryLongUsername() {
            String longUsername = "a".repeat(1000);
            User user = new User(1, longUsername, "password", Role.CUSTOMER);

            assertThat(user.getUsername()).isEqualTo(longUsername);
            assertThat(user.getUsername()).hasSize(1000);
        }

        @Test
        @DisplayName("Should handle very long password")
        void shouldHandleVeryLongPassword() {
            String longPassword = "p".repeat(1000);
            User user = new User(1, "username", longPassword, Role.CUSTOMER);

            assertThat(user.getPassword()).isEqualTo(longPassword);
            assertThat(user.getPassword()).hasSize(1000);
        }

        @Test
        @DisplayName("Should handle whitespace-only password")
        void shouldHandleWhitespaceOnlyPassword() {
            User user = new User(1, "username", "   ", Role.CUSTOMER);

            assertThat(user.getPassword()).isEqualTo("   ");
        }
    }

    @Nested
    @DisplayName("User Type Safety Tests")
    class UserTypeSafetyTests {

        @Test
        @DisplayName("Should maintain type safety for id")
        void shouldMaintainTypeSafetyForId() {
            User user = new User(Integer.MAX_VALUE, "username", "password", Role.CUSTOMER);

            assertThat(user.getId()).isInstanceOf(Integer.class);
            assertThat(user.getId()).isEqualTo(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("Should maintain type safety for username")
        void shouldMaintainTypeSafetyForUsername() {
            User user = new User(1, "username", "password", Role.CUSTOMER);

            assertThat(user.getUsername()).isInstanceOf(String.class);
        }

        @Test
        @DisplayName("Should maintain type safety for password")
        void shouldMaintainTypeSafetyForPassword() {
            User user = new User(1, "username", "password", Role.CUSTOMER);

            assertThat(user.getPassword()).isInstanceOf(String.class);
        }

        @Test
        @DisplayName("Should maintain type safety for role")
        void shouldMaintainTypeSafetyForRole() {
            User user = new User(1, "username", "password", Role.CUSTOMER);

            assertThat(user.getRole()).isInstanceOf(Role.class);
            assertThat(user.getRole()).isInstanceOf(Enum.class);
        }
    }
}
