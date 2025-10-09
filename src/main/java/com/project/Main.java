package com.project;

import com.project.dao.*;
import com.project.service.*;

import java.util.Scanner;

/**
 * Entry point for the Payments Management System.
 * Menu-driven console application supporting Admin, Finance Manager, and Viewer roles.
 */
public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // Ensure database tables exist and default admin is created
        DatabaseSetup.createTablesIfNotExist();

        while (true) {
            System.out.println("\n=== Payments Management System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. Finance Manager Login");
            System.out.println("3. Viewer Login");
            System.out.println("4. Exit");
            System.out.print("Select option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> UserService.adminLogin();         // Admin authentication flow
                case "2" -> UserService.financeManagerLogin(); // Finance Manager authentication
                case "3" -> UserService.viewerLogin();         // Viewer authentication
                case "4" -> {
                    System.out.println("Exiting. Bye!");
                    return;  // Exit the application
                }
                default -> System.out.println("Invalid choice."); // Input validation
            }
        }
    }
}
