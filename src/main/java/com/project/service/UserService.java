package com.project.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import com.project.dao.*;

/**
 * Service class for handling user-related operations.
 * Supports Admin, Finance Manager, and Viewer logins.
 * Admin can create users, list users, and delegate other roles to PaymentService.
 */
public class UserService {
    private static final Scanner sc = new Scanner(System.in);

    /**
     * Admin login flow. Prompts for credentials and opens the Admin menu if valid.
     */
    public static void adminLogin() {
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM users WHERE username=? AND password=? AND role='ADMIN'")) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Admin logged in successfully.");
                    adminMenu(rs.getInt("id"));
                } else {
                    System.out.println("Invalid credentials.");
                }
            }
        } catch (Exception e) {
            System.err.println("Admin login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Displays the Admin menu and handles user input for Admin operations. */
    private static void adminMenu(int adminId) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Create Finance Manager");
            System.out.println("2. Create Viewer");
            System.out.println("3. List Users");
            System.out.println("4. Logout");
            System.out.print("Select option: ");
            String sel = sc.nextLine().trim();
            switch (sel) {
                case "1" -> createUser(adminId, "FINANCE_MANAGER");
                case "2" -> createUser(adminId, "VIEWER");
                case "3" -> listUsers();
                case "4" -> { System.out.println("Admin logged out."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Creates a new user with the specified role.
     * Logs the creation action in the audit trail.
     */
    private static void createUser(int adminId, String role) {
        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine().trim();
            System.out.print("Enter username: ");
            String username = sc.nextLine().trim();
            System.out.print("Enter password: ");
            String password = sc.nextLine().trim();

            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO users(name, username, password, role) VALUES (?, ?, ?, ?)",
                         PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, password);
                ps.setString(4, role);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int newUserId = rs.getInt(1);
                        System.out.println(role + " created with id: " + newUserId);
                        AuditService.logAction(adminId, newUserId, "USER", "Create User",
                                "Created user " + username + " role=" + role);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Create user failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Lists all users from the database with basic details. */
    private static void listUsers() {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, name, username, role, created_at FROM users ORDER BY id");
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Users ---");
            System.out.printf("%-5s %-20s %-15s %-15s %-20s%n", "ID", "Name", "Username", "Role", "Created At");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-15s %-15s %-20s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at"));
            }
        } catch (Exception e) {
            System.err.println("List users failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Delegates Finance Manager login to PaymentService. */
    public static void financeManagerLogin() {
        PaymentService.financeManagerLogin();
    }

    /** Delegates Viewer login to PaymentService. */
    public static void viewerLogin() {
        PaymentService.viewerLogin();
    }
}
