package com.canadaeats;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Console test of creating an account in the Oracle database.
 * Asks for the same fields as the register page.
 * Run with right click > Run File.
 *
 * @author Philip Boyd
 */
public class RegisterDemo {

    public static void main(String[] args) {
        LoginService loginService = new LoginService();
        Scanner in = new Scanner(System.in);

        System.out.println("=== Canada Eats Register ===");
        System.out.print("Username: ");
        String username = in.nextLine();
        System.out.print("Email: ");
        String email = in.nextLine();
        System.out.print("Password: ");
        String password = in.nextLine();
        System.out.print("Confirm Password: ");
        String confirmPassword = in.nextLine();

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        try {
            User user = loginService.register(username, email, password);
            System.out.println("Account created for " + user.getUsername()
                    + " (" + user.getRole() + "), ID " + user.getUserId() + ".");
            System.out.println("You can now log in with LoginDemo.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
        }
    }
}
