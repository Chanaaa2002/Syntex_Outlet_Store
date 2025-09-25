package org.example.application.usecase;

import org.example.application.ports.out.UserRepository;
import org.example.domain.enums.Role;
import org.example.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Use Case Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository);
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with correct credentials")
        void shouldLoginSuccessfullyWithCorrectCredentials() {
            // Given
            String username = "john_doe";
            String password = "password123";
            User expectedUser = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(expectedUser));

            // When
            User result = authService.login(username, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            assertThat(result.getUsername()).isEqualTo(username);
            assertThat(result.getRole()).isEqualTo(Role.CUSTOMER);

            verify(userRepository).findByUsername(username);
            verifyNoMoreInteractions(userRepository);
        }

        @Test
        @DisplayName("Should login successfully with null stored password")
        void shouldLoginSuccessfullyWithNullStoredPassword() {
            // Given
            String username = "demo_user";
            String inputPassword = "any_password";
            User userWithNullPassword = new User(1, username, null, Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(userWithNullPassword));

            // When
            User result = authService.login(username, inputPassword);

            // Then
            assertThat(result).isEqualTo(userWithNullPassword);
            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should login successfully with empty stored password")
        void shouldLoginSuccessfullyWithEmptyStoredPassword() {
            // Given
            String username = "demo_user";
            String inputPassword = "any_password";
            User userWithEmptyPassword = new User(1, username, "", Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(userWithEmptyPassword));

            // When
            User result = authService.login(username, inputPassword);

            // Then
            assertThat(result).isEqualTo(userWithEmptyPassword);
            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should login successfully with blank stored password")
        void shouldLoginSuccessfullyWithBlankStoredPassword() {
            // Given
            String username = "demo_user";
            String inputPassword = "any_password";
            User userWithBlankPassword = new User(1, username, "   ", Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(userWithBlankPassword));

            // When
            User result = authService.login(username, inputPassword);

            // Then
            assertThat(result).isEqualTo(userWithBlankPassword);
            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should fail login with incorrect password")
        void shouldFailLoginWithIncorrectPassword() {
            // Given
            String username = "john_doe";
            String correctPassword = "password123";
            String wrongPassword = "wrongpassword";
            User user = new User(1, username, correctPassword, Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

            // When & Then
            assertThatThrownBy(() -> authService.login(username, wrongPassword))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Invalid username or password");

            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should fail login with non-existent username")
        void shouldFailLoginWithNonExistentUsername() {
            // Given
            String username = "non_existent";
            String password = "password123";

            when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.login(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Invalid username or password");

            verify(userRepository).findByUsername(username);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should handle null or empty username in login")
        void shouldHandleNullOrEmptyUsernameInLogin(String username) {
            // Given
            String password = "password123";

            when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.login(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Invalid username or password");

            verify(userRepository).findByUsername(username);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should handle null or empty password in login")
        void shouldHandleNullOrEmptyPasswordInLogin(String password) {
            // Given
            String username = "john_doe";
            User user = new User(1, username, "real_password", Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

            // When & Then
            assertThatThrownBy(() -> authService.login(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Invalid username or password");

            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should handle repository throwing exception")
        void shouldHandleRepositoryThrowingException() {
            // Given
            String username = "john_doe";
            String password = "password123";

            when(userRepository.findByUsername(username)).thenThrow(new RuntimeException("Database error"));

            // When & Then
            assertThatThrownBy(() -> authService.login(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Database error");

            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should login with case-sensitive username")
        void shouldLoginWithCaseSensitiveUsername() {
            // Given
            String username = "John_Doe";
            String password = "password123";
            User user = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.findByUsername("john_doe")).thenReturn(Optional.empty());
            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

            // When
            User result = authService.login(username, password);

            // Then
            assertThat(result).isEqualTo(user);
            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should handle special characters in credentials")
        void shouldHandleSpecialCharactersInCredentials() {
            // Given
            String username = "user@domain.com";
            String password = "p@ssw0rd!#$";
            User user = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

            // When
            User result = authService.login(username, password);

            // Then
            assertThat(result).isEqualTo(user);
            verify(userRepository).findByUsername(username);
        }
    }

    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should register new user successfully")
        void shouldRegisterNewUserSuccessfully() {
            // Given
            String username = "new_user";
            String password = "password123";
            User expectedUser = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenReturn(expectedUser);

            // When
            User result = authService.register(username, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            assertThat(result.getUsername()).isEqualTo(username);
            assertThat(result.getRole()).isEqualTo(Role.CUSTOMER);

            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
            verifyNoMoreInteractions(userRepository);
        }

        @Test
        @DisplayName("Should register user with null password")
        void shouldRegisterUserWithNullPassword() {
            // Given
            String username = "new_user";
            String password = null;
            User expectedUser = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenReturn(expectedUser);

            // When
            User result = authService.register(username, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
        }

        @Test
        @DisplayName("Should fail registration with existing username")
        void shouldFailRegistrationWithExistingUsername() {
            // Given
            String username = "existing_user";
            String password = "password123";

            when(userRepository.existsByUsername(username)).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> authService.register(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Username already exists: " + username);

            verify(userRepository).existsByUsername(username);
            verify(userRepository, never()).createCustomer(any(), any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("Should fail registration with null or empty username")
        void shouldFailRegistrationWithNullOrEmptyUsername(String username) {
            // Given
            String password = "password123";

            // When & Then
            assertThatThrownBy(() -> authService.register(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Username cannot be empty");

            verify(userRepository, never()).existsByUsername(any());
            verify(userRepository, never()).createCustomer(any(), any());
        }

        @ParameterizedTest
        @ValueSource(strings = {"   ", "\t", "\n", "  \t  \n  "})
        @DisplayName("Should fail registration with whitespace-only username")
        void shouldFailRegistrationWithWhitespaceOnlyUsername(String username) {
            // Given
            String password = "password123";

            // When & Then
            assertThatThrownBy(() -> authService.register(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Username cannot be empty");

            verify(userRepository, never()).existsByUsername(any());
            verify(userRepository, never()).createCustomer(any(), any());
        }

        @Test
        @DisplayName("Should handle repository exception during username check")
        void shouldHandleRepositoryExceptionDuringUsernameCheck() {
            // Given
            String username = "new_user";
            String password = "password123";

            when(userRepository.existsByUsername(username)).thenThrow(new RuntimeException("Database error"));

            // When & Then
            assertThatThrownBy(() -> authService.register(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Database error");

            verify(userRepository).existsByUsername(username);
            verify(userRepository, never()).createCustomer(any(), any());
        }

        @Test
        @DisplayName("Should handle repository exception during user creation")
        void shouldHandleRepositoryExceptionDuringUserCreation() {
            // Given
            String username = "new_user";
            String password = "password123";

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenThrow(new RuntimeException("Creation failed"));

            // When & Then
            assertThatThrownBy(() -> authService.register(username, password))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Creation failed");

            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
        }

        @Test
        @DisplayName("Should register user with very long username")
        void shouldRegisterUserWithVeryLongUsername() {
            // Given
            String longUsername = "a".repeat(255);
            String password = "password123";
            User expectedUser = new User(1, longUsername, password, Role.CUSTOMER);

            when(userRepository.existsByUsername(longUsername)).thenReturn(false);
            when(userRepository.createCustomer(longUsername, password)).thenReturn(expectedUser);

            // When
            User result = authService.register(longUsername, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            verify(userRepository).existsByUsername(longUsername);
            verify(userRepository).createCustomer(longUsername, password);
        }

        @Test
        @DisplayName("Should register user with special characters in username")
        void shouldRegisterUserWithSpecialCharactersInUsername() {
            // Given
            String username = "user@domain.com";
            String password = "password123";
            User expectedUser = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenReturn(expectedUser);

            // When
            User result = authService.register(username, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
        }

        @Test
        @DisplayName("Should register user with empty password")
        void shouldRegisterUserWithEmptyPassword() {
            // Given
            String username = "new_user";
            String password = "";
            User expectedUser = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenReturn(expectedUser);

            // When
            User result = authService.register(username, password);

            // Then
            assertThat(result).isEqualTo(expectedUser);
            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
        }
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create AuthService with valid repository")
        void shouldCreateAuthServiceWithValidRepository() {
            // When
            AuthService service = new AuthService(userRepository);

            // Then
            assertThat(service).isNotNull();
        }

        @Test
        @DisplayName("Should create AuthService with null repository")
        void shouldCreateAuthServiceWithNullRepository() {
            // When & Then - Should not throw exception at construction
            assertThatCode(() -> new AuthService(null)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when using AuthService with null repository")
        void shouldFailWhenUsingAuthServiceWithNullRepository() {
            // Given
            AuthService service = new AuthService(null);

            // When & Then
            assertThatThrownBy(() -> service.login("user", "pass"))
                    .isInstanceOf(NullPointerException.class);

            assertThatThrownBy(() -> service.register("user", "pass"))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Integration-like Tests")
    class IntegrationLikeTests {

        @Test
        @DisplayName("Should handle login after registration")
        void shouldHandleLoginAfterRegistration() {
            // Given
            String username = "new_user";
            String password = "password123";
            User registeredUser = new User(1, username, password, Role.CUSTOMER);

            // Registration setup
            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.createCustomer(username, password)).thenReturn(registeredUser);

            // Login setup
            when(userRepository.findByUsername(username)).thenReturn(Optional.of(registeredUser));

            // When
            User registered = authService.register(username, password);
            User loggedIn = authService.login(username, password);

            // Then
            assertThat(registered).isEqualTo(registeredUser);
            assertThat(loggedIn).isEqualTo(registeredUser);

            verify(userRepository).existsByUsername(username);
            verify(userRepository).createCustomer(username, password);
            verify(userRepository).findByUsername(username);
        }

        @Test
        @DisplayName("Should handle multiple login attempts")
        void shouldHandleMultipleLoginAttempts() {
            // Given
            String username = "john_doe";
            String password = "password123";
            User user = new User(1, username, password, Role.CUSTOMER);

            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

            // When
            User result1 = authService.login(username, password);
            User result2 = authService.login(username, password);
            User result3 = authService.login(username, password);

            // Then
            assertThat(result1).isEqualTo(user);
            assertThat(result2).isEqualTo(user);
            assertThat(result3).isEqualTo(user);

            verify(userRepository, times(3)).findByUsername(username);
        }
    }
}
