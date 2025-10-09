package com.project.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Handles database connection management for the application.
 * Provides a single method to obtain a JDBC connection to PostgreSQL.
 */
public class DbConnection {

    // JDBC connection URL; update credentials if needed
    private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/db?currentSchema=public&user=kishorbhushant&password=root";

    /**
     * Returns a new Connection object to the PostgreSQL database.
     *
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL);
    }
}
