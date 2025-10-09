package com.project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Handles database table creation and ensures a default admin user exists.
 * This class runs at startup to guarantee required tables are present.
 */
public class DatabaseSetup {

    /**
     * Creates the necessary tables if they do not exist already:
     * - users
     * - payments
     * - audit_trail
     * Also ensures a default admin user is present.
     */
    public static void createTablesIfNotExist() {
        // SQL statement to create 'users' table
        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                role VARCHAR(20) CHECK (role IN ('ADMIN','FINANCE_MANAGER','VIEWER')) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        // SQL statement to create 'payments' table
        String paymentsTable = """
            CREATE TABLE IF NOT EXISTS payments (
                id SERIAL PRIMARY KEY,
                payment_type VARCHAR(20) CHECK (payment_type IN ('INCOMING','OUTGOING')) NOT NULL,
                category VARCHAR(50) NOT NULL,
                amount NUMERIC(12,2) NOT NULL,
                status VARCHAR(20) CHECK (status IN ('PENDING','PROCESSING','COMPLETED')) DEFAULT 'PENDING',
                description TEXT,
                created_by INT REFERENCES users(id),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP
            )
            """;

        // SQL statement to create 'audit_trail' table
        String auditTable = """
            CREATE TABLE IF NOT EXISTS audit_trail (
                id SERIAL PRIMARY KEY,
                action VARCHAR(200),
                performed_by INT REFERENCES users(id),
                target_id INT,
                target_type VARCHAR(50),
                details TEXT,
                performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        // Execute table creation statements
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement()) {

            st.execute(usersTable);
            st.execute(paymentsTable);
            st.execute(auditTable);

            // Ensure default admin user exists
            ensureDefaultAdmin(conn);

            System.out.println("Database tables ensured.");
        } catch (Exception e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a default admin user if it does not already exist.
     * Default credentials: username=admin, password=admin123
     *
     * @param conn Active database connection
     */
    private static void ensureDefaultAdmin(Connection conn) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM users WHERE username = ?")) {

            ps.setString(1, "admin");

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    // Insert default admin user
                    try (PreparedStatement insert = conn.prepareStatement(
                            "INSERT INTO users(name, username, password, role) VALUES (?, ?, ?, ?)")) {
                        insert.setString(1, "Admin");
                        insert.setString(2, "admin");
                        insert.setString(3, "admin123"); // default password; change for production
                        insert.setString(4, "ADMIN");
                        insert.executeUpdate();
                        System.out.println("Default admin created (username=admin, password=admin123).");
                    }
                } else {
                    System.out.println("Admin user already exists.");
                }
            }

        } catch (Exception e) {
            System.err.println("Error ensuring default admin: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
