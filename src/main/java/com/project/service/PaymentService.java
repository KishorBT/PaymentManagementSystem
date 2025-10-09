package com.project.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import com.project.dao.*;

/**
 * Service class for handling payment-related operations.
 * Supports Finance Manager and Viewer roles.
 * Finance Manager can add/update payments, generate reports, and view audit trail.
 * Viewer can only view monthly or quarterly reports.
 */
public class PaymentService {
    private static final Scanner sc = new Scanner(System.in);

    /**
     * Finance Manager login flow.
     * Prompts for credentials and opens the Finance Manager menu if valid.
     */
    public static void financeManagerLogin() {
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id FROM users WHERE username=? AND password=? AND role='FINANCE_MANAGER'")) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int managerId = rs.getInt("id");
                    System.out.println("Finance Manager logged in.");
                    financeMenu(managerId);
                } else {
                    System.out.println("Invalid credentials or not a finance manager.");
                }
            }
        } catch (Exception e) {
            System.err.println("Finance login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Displays the Finance Manager menu with available operations. */
    private static void financeMenu(int managerId) {
        while (true) {
            System.out.println("\n--- Finance Manager Menu ---");
            System.out.println("1. Add Payment");
            System.out.println("2. Update Payment Status");
            System.out.println("3. View All Payments");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Generate Quarterly Report");
            System.out.println("6. View Audit Trail");
            System.out.println("7. Logout");
            System.out.print("Select option: ");
            String sel = sc.nextLine().trim();
            switch (sel) {
                case "1" -> addPayment(managerId);
                case "2" -> updatePaymentStatus(managerId);
                case "3" -> viewAllPayments();
                case "4" -> generateReportMonthly();
                case "5" -> generateReportQuarterly();
                case "6" -> AuditService.viewAuditTrail();
                case "7" -> { System.out.println("Logged out."); return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    /** Adds a new payment record into the database and logs the action. */
    private static void addPayment(int managerId) {
        try {
            System.out.print("Payment Type (INCOMING/OUTGOING): ");
            String type = sc.nextLine().trim().toUpperCase();
            System.out.print("Category (SALARY/VENDOR_PAYMENT/CLIENT_INVOICE): ");
            String category = sc.nextLine().trim().toUpperCase().replace(' ', '_');
            System.out.print("Amount: ");
            double amount = Double.parseDouble(sc.nextLine().trim());
            System.out.print("Description: ");
            String desc = sc.nextLine().trim();

            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO payments(payment_type, category, amount, status, description, created_by) VALUES (?, ?, ?, 'PENDING', ?, ?)",
                         PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, type);
                ps.setString(2, category);
                ps.setDouble(3, amount);
                ps.setString(4, desc);
                ps.setInt(5, managerId);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int paymentId = rs.getInt(1);
                        System.out.println("Payment added with id: " + paymentId);
                        AuditService.logAction(managerId, paymentId, "PAYMENT", "Add Payment",
                                "Added payment type=" + type + " amount=" + amount);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Add payment failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Updates the status of an existing payment and logs the action. */
    private static void updatePaymentStatus(int managerId) {
        try {
            System.out.print("Enter Payment ID: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("New Status (PENDING/PROCESSING/COMPLETED): ");
            String status = sc.nextLine().trim().toUpperCase();

            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE payments SET status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?")) {

                ps.setString(1, status);
                ps.setInt(2, id);
                int updated = ps.executeUpdate();
                if (updated > 0) {
                    System.out.println("Status updated.");
                    AuditService.logAction(managerId, id, "PAYMENT", "Update Status", "Updated to " + status);
                } else {
                    System.out.println("Payment not found.");
                }
            }
        } catch (Exception e) {
            System.err.println("Update status failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Displays all payment records in the database. */
    private static void viewAllPayments() {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.id, p.payment_type, p.category, p.amount, p.status, p.description, u.username AS created_by, p.created_at " +
                             "FROM payments p LEFT JOIN users u ON p.created_by = u.id ORDER BY p.created_at DESC");
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- All Payments ---");
            System.out.printf("%-5s %-10s %-20s %-10s %-12s %-12s %-20s%n",
                    "ID", "Type", "Category", "Amount", "Status", "CreatedBy", "CreatedAt");
            while (rs.next()) {
                System.out.printf("%-5d %-10s %-20s %-10.2f %-12s %-12s %-20s%n",
                        rs.getInt("id"),
                        rs.getString("payment_type"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getString("created_by"),
                        rs.getTimestamp("created_at"));
            }
        } catch (Exception e) {
            System.err.println("View payments failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Generates a monthly report of payments filtered by year and month. */
    private static void generateReportMonthly() {
        try {
            System.out.print("Enter Year (e.g. 2025): ");
            int year = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter Month (1-12): ");
            int month = Integer.parseInt(sc.nextLine().trim());

            String query = "SELECT id, payment_type, category, amount, status, created_at FROM payments " +
                    "WHERE EXTRACT(YEAR FROM created_at)=? AND EXTRACT(MONTH FROM created_at)=? ORDER BY created_at";
            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(query)) {

                ps.setInt(1, year);
                ps.setInt(2, month);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\n--- Monthly Report ---");
                    while (rs.next()) {
                        System.out.printf("ID:%d | Type:%s | Cat:%s | Amount:%.2f | Status:%s | Date:%s%n",
                                rs.getInt("id"),
                                rs.getString("payment_type"),
                                rs.getString("category"),
                                rs.getDouble("amount"),
                                rs.getString("status"),
                                rs.getTimestamp("created_at"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Generate monthly report failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Generates a quarterly report of payments filtered by year and quarter. */
    private static void generateReportQuarterly() {
        try {
            System.out.print("Enter Year (e.g. 2025): ");
            int year = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter Quarter (1-4): ");
            int quarter = Integer.parseInt(sc.nextLine().trim());

            String query = "SELECT id, payment_type, category, amount, status, created_at FROM payments " +
                    "WHERE EXTRACT(YEAR FROM created_at)=? AND EXTRACT(QUARTER FROM created_at)=? ORDER BY created_at";
            try (Connection conn = DbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(query)) {

                ps.setInt(1, year);
                ps.setInt(2, quarter);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\n--- Quarterly Report ---");
                    while (rs.next()) {
                        System.out.printf("ID:%d | Type:%s | Cat:%s | Amount:%.2f | Status:%s | Date:%s%n",
                                rs.getInt("id"),
                                rs.getString("payment_type"),
                                rs.getString("category"),
                                rs.getDouble("amount"),
                                rs.getString("status"),
                                rs.getTimestamp("created_at"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Generate quarterly report failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Viewer login flow. Allows read-only access to reports. */
    public static void viewerLogin() {
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id FROM users WHERE username=? AND password=? AND role='VIEWER'")) {

            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Viewer logged in.");
                    viewerMenu();
                } else {
                    System.out.println("Invalid credentials or not a viewer.");
                }
            }
        } catch (Exception e) {
            System.err.println("Viewer login error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Displays the viewer menu for read-only reports. */
    private static void viewerMenu() {
        while (true) {
            System.out.println("\n--- Viewer Menu ---");
            System.out.println("1. View Monthly Report");
            System.out.println("2. View Quarterly Report");
            System.out.println("3. Logout");
            System.out.print("Select option: ");
            String sel = sc.nextLine().trim();
            switch (sel) {
                case "1" -> generateReportMonthly();
                case "2" -> generateReportQuarterly();
                case "3" -> { System.out.println("Logged out."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
