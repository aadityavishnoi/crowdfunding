package com.crowdfunding.listener;

import com.crowdfunding.dao.ConnectionPool;
import com.crowdfunding.dao.DatabaseHelper;
import com.crowdfunding.exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Application context listener for initialization and cleanup.
 * Handles database initialization on startup and resource cleanup on shutdown.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            logger.info("Initializing crowdfunding application...");

            // Initialize database schema and seed data
            DatabaseHelper.initialize();

            // Log connection pool status
            logger.info("Connection pool status: {}", ConnectionPool.getPoolStats());

            logger.info("Application initialized successfully");

        } catch (DatabaseException e) {
            logger.error("CRITICAL: Failed to initialize application", e);
            throw new RuntimeException("Application initialization failed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Shutting down crowdfunding application...");

        // Cleanup connection pool
        ConnectionPool.shutdown();

        logger.info("Application shut down successfully");
    }
}
