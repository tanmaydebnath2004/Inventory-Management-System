package com.inventory.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DatabaseConnection – manages a HikariCP connection pool.
 *
 * Usage:
 *   try (Connection con = DatabaseConnection.getConnection()) {
 *       // use con …
 *   }
 *
 * Call DatabaseConnection.shutdown() when the application exits.
 */
public class DatabaseConnection {

    private static HikariDataSource dataSource;
    private static boolean          available = false;   // false until pool is open

    // ── Initialise pool (called once from Main) ───────────────────────────────
    public static void initialize() {
        DatabaseConfig.writeDefaultConfigIfMissing();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DatabaseConfig.getUrl());
        config.setUsername(DatabaseConfig.getUser());
        config.setPassword(DatabaseConfig.getPassword());
        config.setDriverClassName(DatabaseConfig.getDriver());

        // Pool sizing
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5_000);          // 5 s
        config.setIdleTimeout(300_000);              // 5 min
        config.setMaxLifetime(600_000);              // 10 min
        config.setPoolName("InventoryPool");

        // Validate on borrow
        config.setConnectionTestQuery("SELECT 1");

        try {
            dataSource = new HikariDataSource(config);
            available  = true;
            System.out.println("[DB] Connection pool initialised successfully.");
        } catch (Exception e) {
            available = false;
            System.err.println("[DB] Could not connect to MySQL: " + e.getMessage());
            System.err.println("[DB] Falling back to local file storage.");
        }
    }

    /**
     * Returns a connection from the pool.
     *
     * @throws SQLException if the pool is not available or a connection
     *                      cannot be obtained.
     */
    public static Connection getConnection() throws SQLException {
        if (!available || dataSource == null) {
            throw new SQLException("MySQL connection pool is not available.");
        }
        return dataSource.getConnection();
    }

    /** Returns true when MySQL is reachable and the pool is open. */
    public static boolean isAvailable() { return available; }

    /** Closes all pool connections – call on application exit. */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[DB] Connection pool shut down.");
        }
    }
}
