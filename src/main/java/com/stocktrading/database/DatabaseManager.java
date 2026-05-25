package com.stocktrading.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton DatabaseManager that provides and manages a single JDBC connection.
 * For a production system, replace with a HikariCP connection pool.
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;

    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            openConnection();
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC driver not found.", e);
        }
    }

    // ── Singleton accessor ───────────────────────────────────────────────────

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // ── Connection management ────────────────────────────────────────────────

    private void openConnection() {
        try {
            connection = DriverManager.getConnection(
                    DatabaseConfig.getJdbcUrl(),
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);
            connection.setAutoCommit(true);
            LOGGER.info("Database connection established.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database: " + e.getMessage(), e);
            connection = null;
        }
    }

    /**
     * Returns a valid connection, re-opening if closed/null.
     */
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                LOGGER.warning("Connection was closed. Re-opening...");
                openConnection();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error checking connection state.", e);
            openConnection();
        }
        return connection;
    }

    /**
     * Quick connectivity check.
     */
    public boolean testConnection() {
        Connection c = getConnection();
        if (c == null) return false;
        try {
            return c.isValid(DatabaseConfig.CONNECTION_TIMEOUT_MS);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Cleanly close the connection on application shutdown.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    LOGGER.info("Database connection closed.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing connection.", e);
            }
        }
    }
}
