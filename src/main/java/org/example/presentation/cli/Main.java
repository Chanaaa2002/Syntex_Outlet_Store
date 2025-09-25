package org.example.presentation.cli;

import org.example.infrastructure.config.Wiring;

public class Main {
    public static void main(String[] args) {
        new LoginController(Wiring.getInstance().getAuthService()).run();
    }
}
