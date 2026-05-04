package org.example.presentation.cli.controller;

import org.example.application.ports.in.AuthUseCase;
import org.example.domain.model.User;
import org.example.presentation.cli.LoginController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.example.domain.enums.Role;
import org.example.domain.model.User;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LoginControllerTest {

    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @AfterEach
    void restoreSystemStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void shouldShowMainMenuAndExit() {
        AuthUseCase auth = mock(AuthUseCase.class);

        String output = runController("3\n", auth);

        assertThat(output).contains("Synex Outlet Store");
        assertThat(output).contains("1) Login");
        assertThat(output).contains("2) Register as Customer");
        assertThat(output).contains("Thank you for visiting SYOS");
    }

    @Test
    void shouldShowInvalidMainMenuOptionThenExit() {
        AuthUseCase auth = mock(AuthUseCase.class);

        String output = runController("""
                99
                3
                """, auth);

        assertThat(output).contains("Invalid option. Please try again.");
        assertThat(output).contains("Thank you for visiting SYOS");
    }

    @Test
    void shouldRejectEmptyUsernameDuringRegistration() {
        AuthUseCase auth = mock(AuthUseCase.class);

        String output = runController("""
                2
                
                """, auth);

        verify(auth, never()).register(anyString(), anyString());

        assertThat(output).contains("Customer Registration");
        assertThat(output).contains("Username cannot be empty");
    }

    @Test
    void shouldRegisterCustomerAndNotStartShopping() {
        AuthUseCase auth = mock(AuthUseCase.class);

        User newUser = new User(13, "poojana", "pass123", Role.CUSTOMER);

        when(auth.register("poojana", "pass123")).thenReturn(newUser);

        String output = runController("""
            2
            poojana
            pass123
            n
            """, auth);

        verify(auth).register("poojana", "pass123");

        assertThat(output).contains("Customer registered successfully");
        assertThat(output).contains("Welcome, poojana");
        assertThat(output).contains("You can now log in with your credentials");
    }

    @Test
    void shouldShowRegistrationFailureMessage() {
        AuthUseCase auth = mock(AuthUseCase.class);

        when(auth.register("poojana", "pass123"))
                .thenThrow(new RuntimeException("Username already exists"));

        String output = runController("""
                2
                poojana
                pass123
                """, auth);

        verify(auth).register("poojana", "pass123");

        assertThat(output).contains("Registration failed: Username already exists");
        assertThat(output).contains("Please try again with different credentials");
    }

    @Test
    void shouldShowLoginFailureAndReturnToMainMenu() {
        AuthUseCase auth = mock(AuthUseCase.class);

        when(auth.login("wrong", "badpass"))
                .thenThrow(new RuntimeException("Invalid username or password"));

        String output = runController("""
                1
                wrong
                badpass
                3
                3
                """, auth);

        verify(auth).login("wrong", "badpass");

        assertThat(output).contains("*** LOGIN ***");
        assertThat(output).contains("Login failed: Invalid username or password");
        assertThat(output).contains("Return to main menu");
        assertThat(output).contains("Thank you for visiting SYOS");
    }

    @Test
    void shouldShowLoginFailureAndGoToRegistration() {
        AuthUseCase auth = mock(AuthUseCase.class);

        when(auth.login("wrong", "badpass"))
                .thenThrow(new RuntimeException("Invalid username or password"));

        User newUser = new User(14, "newcustomer", "pass123", Role.CUSTOMER);

        when(auth.register("newcustomer", "pass123")).thenReturn(newUser);

        String output = runController("""
            1
            wrong
            badpass
            2
            newcustomer
            pass123
            n
            """, auth);

        verify(auth).login("wrong", "badpass");
        verify(auth).register("newcustomer", "pass123");

        assertThat(output).contains("Login failed");
        assertThat(output).contains("Customer registered successfully");
        assertThat(output).contains("Welcome, newcustomer");
    }

    @Test
    void shouldRetryLoginAfterLoginFailure() {
        AuthUseCase auth = mock(AuthUseCase.class);

        when(auth.login("wrong", "badpass"))
                .thenThrow(new RuntimeException("Invalid username or password"));

        when(auth.login("wrong2", "badpass2"))
                .thenThrow(new RuntimeException("Still invalid"));

        String output = runController("""
                1
                wrong
                badpass
                1
                wrong2
                badpass2
                3
                3
                """, auth);

        verify(auth).login("wrong", "badpass");
        verify(auth).login("wrong2", "badpass2");

        assertThat(output).contains("Login failed: Invalid username or password");
        assertThat(output).contains("Login failed: Still invalid");
        assertThat(output).contains("Thank you for visiting SYOS");
    }

    @Test
    void shouldHandleInvalidRetryChoiceAfterFailedLogin() {
        AuthUseCase auth = mock(AuthUseCase.class);

        when(auth.login("wrong", "badpass"))
                .thenThrow(new RuntimeException("Invalid username or password"));

        String output = runController("""
                1
                wrong
                badpass
                99
                3
                """, auth);

        verify(auth).login("wrong", "badpass");

        assertThat(output).contains("Invalid option. Returning to main menu.");
        assertThat(output).contains("Thank you for visiting SYOS");
    }

    private String runController(String input, AuthUseCase auth) {
        String safeInput = input + "\n3\n3\n3\n";

        ByteArrayInputStream testInput = new ByteArrayInputStream(safeInput.getBytes());
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        System.setOut(new PrintStream(testOutput));

        LoginController controller = new LoginController(auth, new Scanner(testInput));
        controller.run();

        return testOutput.toString();
    }
}