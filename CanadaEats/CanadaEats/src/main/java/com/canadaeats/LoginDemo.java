package com.canadaeats;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Console test of the login against the Oracle database.
 * Run with right click > Run File.
 *
 * @author Philip Boyd
 */
public class LoginDemo {

    public static void main(String[] args) {
        LoginService loginService = new LoginService();
        Scanner in = new Scanner(System.in);

        System.out.println("=== Canada Eats Login ===");
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Username: ");
            String username = in.nextLine().trim();
            System.out.print("Password: ");
            String password = in.nextLine();

            try {
                User user = loginService.login(username, password);
                if (user != null) {
                    System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
                    return;
                }
                System.out.println("Invalid username or password.");
            } catch (SQLException e) {
                System.out.println("Could not connect to the database: " + e.getMessage());
                return;
            }
        }
        System.out.println("Too many failed attempts.");
    }
}
