package com.stocktrading.database;

/**
 * Central database configuration.
 * Change these values to match your local MySQL setup.
 */
public class DatabaseConfig {

    // ── Connection settings ──────────────────────────────────────────────────
    public static final String HOST     = "localhost";
    public static final int    PORT     = 3306;
    public static final String DATABASE = "stock_trading_db";
    public static final String USERNAME = "root";
    public static final String PASSWORD = "Omii";          // <- set your MySQL root password

    // ── Connection pool settings ─────────────────────────────────────────────
    public static final int    MAX_POOL_SIZE        = 10;
    public static final int    CONNECTION_TIMEOUT_MS = 5000;

    // ── Derived JDBC URL ─────────────────────────────────────────────────────
    public static String getJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true" +
                "&serverTimezone=UTC&characterEncoding=UTF-8",
                HOST, PORT, DATABASE);
    }

    private DatabaseConfig() {}   // utility class
}
