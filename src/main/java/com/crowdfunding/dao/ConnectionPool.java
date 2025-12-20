package com.crowdfunding.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Connection pool manager using HikariCP for efficient database connection
 * management.
 * Implements thread-safe singleton pattern to ensure single pool instance
 * across the application.
 * 
 * <p>
 * HikariCP provides:
 * <ul>
 * <li>Connection pooling for better performance</li>
 * <li>Automatic connection validation</li>
 * <li>Connection leak detection</li>
 * <li>Thread-safe operations</li>
 * </ul>
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class ConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);
    private static HikariDataSource dataSource;
    private static final Object lock = new Object();

    // Database configuration
    private static final String DB_URL = "jdbc:sqlite:crowdfund_improved.db";
    private static final int MAX_POOL_SIZE = 10;
    private static final int MIN_IDLE = 2;
    private static final long CONNECTION_TIMEOUT = 30000; // 30 seconds
    private static final long IDLE_TIMEOUT = 600000; // 10 minutes
    private static final long MAX_LIFETIME = 1800000; // 30 minutes

    /**
     * Private constructor to prevent instantiation.
     */
    private ConnectionPool() {
    }

    /**
     * Initializes the connection pool with HikariCP configuration.
     * This method is called automatically on first connection request.
     */
    private static void initialize() {
        synchronized (lock) {
            if (dataSource == null) {
                try {
                    logger.info("Initializing HikariCP connection pool...");

                    HikariConfig config = new HikariConfig();
                    config.setJdbcUrl(DB_URL);
                    config.setMaximumPoolSize(MAX_POOL_SIZE);
                    config.setMinimumIdle(MIN_IDLE);
                    config.setConnectionTimeout(CONNECTION_TIMEOUT);
                    config.setIdleTimeout(IDLE_TIMEOUT);
                    config.setMaxLifetime(MAX_LIFETIME);
                    config.setPoolName("CrowdfundingPool");

                    // SQLite specific settings
                    config.addDataSourceProperty("cachePrepStmts", "true");
                    config.addDataSourceProperty("prepStmtCacheSize", "250");
                    config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

                    // Connection test query
                    config.setConnectionTestQuery("SELECT 1");

                    dataSource = new HikariDataSource(config);

                    logger.info("Connection pool initialized successfully");
                } catch (Exception e) {
                    logger.error("Failed to initialize connection pool", e);
                    throw new RuntimeException("Connection pool initialization failed", e);
                }
            }
        }
    }

    /**
     * Gets a connection from the pool.
     * Automatically initializes the pool on first call.
     * 
     * @return A database connection from the pool
     * @throws SQLException if unable to get a connection
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            initialize();
        }

        Connection conn = dataSource.getConnection();
        // Enable foreign keys for SQLite
        conn.createStatement().execute("PRAGMA foreign_keys = ON");

        return conn;
    }

    /**
     * Shuts down the connection pool and releases all resources.
     * Should be called during application shutdown.
     */
    public static void shutdown() {
        synchronized (lock) {
            if (dataSource != null && !dataSource.isClosed()) {
                logger.info("Shutting down connection pool...");
                dataSource.close();
                dataSource = null;
                logger.info("Connection pool shut down successfully");
            }
        }
    }

    /**
     * Gets the current pool statistics for monitoring.
     * 
     * @return String containing pool statistics
     */
    public static String getPoolStats() {
        if (dataSource != null) {
            return String.format("Pool Stats - Active: %d, Idle: %d, Total: %d, Waiting: %d",
                    dataSource.getHikariPoolMXBean().getActiveConnections(),
                    dataSource.getHikariPoolMXBean().getIdleConnections(),
                    dataSource.getHikariPoolMXBean().getTotalConnections(),
                    dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
        }
        return "Pool not initialized";
    }

    /**
     * Checks if the connection pool is initialized and healthy.
     * 
     * @return true if pool is ready, false otherwise
     */
    public static boolean isHealthy() {
        return dataSource != null && !dataSource.isClosed();
    }
}
