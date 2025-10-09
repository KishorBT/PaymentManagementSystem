package com.project.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.project.dao.*;

/**
 * Service class to handle audit trail operations.
 * Logs all actions performed by users and provides a method to view the audit trail.
 */
public class AuditService {

    /**
     * Logs an action to the audit_trail table.
     *
     * @param performedBy ID of the user performing the action (nullable)
     * @param targetId ID of the entity affected (nullable)
     * @param targetType Type of the entity affected (e.g., "USER", "PAYMENT")
     * @param action Short description of the action performed
     * @param details Additional details about the action
     */
    public static void logAction(Integer performedBy, Integer targetId, String targetType, String action, String details) {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO audit_trail(action, performed_by, target_id, target_type, details) VALUES (?, ?, ?, ?, ?)")) {

            ps.setString(1, action);
            if (performedBy != null) ps.setInt(2, performedBy); else ps.setNull(2, java.sql.Types.INTEGER);
            if (targetId != null) ps.setInt(3, targetId); else ps.setNull(3, java.sql.Types.INTEGER);
            ps.setString(4, targetType);
            ps.setString(5, details);
            ps.executeUpdate();

        } catch (Exception e) {
            System.err.println("Failed to log audit: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Fetches and displays the entire audit trail from the database.
     * Shows ID, timestamp, user who performed the action, target type & ID, and action/details.
     */
    public static void viewAuditTrail() {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM audit_trail ORDER BY performed_at DESC");
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Audit Trail ---");
            System.out.printf("%-5s %-20s %-10s %-8s %-12s %-30s%n",
                    "ID", "Performed At", "ByUser", "TType", "TID", "Action/Details");

            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10s %-8s %-12s %-30s%n",
                        rs.getInt("id"),
                        rs.getTimestamp("performed_at"),
                        rs.getObject("performed_by"),
                        rs.getString("target_type"),
                        rs.getObject("target_id"),
                        rs.getString("action") + " / " + rs.getString("details"));
            }

        } catch (Exception e) {
            System.err.println("Failed to fetch audit trail: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
