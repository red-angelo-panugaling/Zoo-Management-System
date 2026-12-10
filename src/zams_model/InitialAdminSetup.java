package zams_model;

import java.io.Console;
import java.sql.SQLException;
import java.util.Arrays;

public final class InitialAdminSetup {
    private InitialAdminSetup() {
    }

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Run this one-time setup from a system console.");
            return;
        }

        String username = console.readLine("Initial administrator username: ");
        char[] password = console.readPassword("Initial administrator password: ");
        char[] confirmation = console.readPassword("Confirm password: ");
        try {
            if (password == null || confirmation == null) {
                System.err.println("Password input was interrupted.");
                return;
            }
            if (!Arrays.equals(password, confirmation)) {
                System.err.println("The passwords did not match.");
                return;
            }
            new UserDAO().bootstrapInitialAdmin(username, password);
            console.printf("Initial administrator account created.%n");
        } catch (IllegalArgumentException | SQLException e) {
            System.err.println("Initial administrator setup failed: " + e.getMessage());
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            if (confirmation != null) {
                Arrays.fill(confirmation, '\0');
            }
        }
    }
}
