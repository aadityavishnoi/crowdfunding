package com.crowdfunding.util;

import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.exception.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Utility class for managing database transactions.
 * Provides centralized transaction handling with proper isolation levels and
 * rollback support.
 * 
 * <p>
 * Usage example:
 * 
 * <pre>
 * TransactionManager.executeInTransaction(conn -> {
 *     // Your transactional operations here
 *     dao.insert(...);
 *     dao.update(...);
 * });
 * </pre>
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class TransactionManager {

    private static final Logger logger = LoggerFactory.getLogger(TransactionManager.class);

    /**
     * Functional interface for transaction operations.
     */
    @FunctionalInterface
    public interface TransactionOperation {
        void execute(Connection conn) throws Exception;
    }

    /**
     * Executes the given operation within a transaction with SERIALIZABLE isolation
     * level.
     * Automatically commits on success and rolls back on failure.
     * 
     * @param conn      The database connection
     * @param operation The operation to execute
     * @throws DatabaseException if transaction fails
     */
    public static void executeInTransaction(Connection conn, TransactionOperation operation)
            throws DatabaseException {
        executeInTransaction(conn, operation, Connection.TRANSACTION_SERIALIZABLE);
    }

    /**
     * Executes the given operation within a transaction with specified isolation
     * level.
     * Automatically commits on success and rolls back on failure.
     * 
     * @param conn           The database connection
     * @param operation      The operation to execute
     * @param isolationLevel The transaction isolation level
     * @throws DatabaseException if transaction fails
     */
    public static void executeInTransaction(Connection conn, TransactionOperation operation,
            int isolationLevel) throws DatabaseException {
        boolean originalAutoCommit = true;
        int originalIsolation = Connection.TRANSACTION_READ_COMMITTED;

        try {
            // Save original settings
            originalAutoCommit = conn.getAutoCommit();
            originalIsolation = conn.getTransactionIsolation();

            // Configure transaction
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(isolationLevel);

            logger.debug("Transaction started with isolation level: {}", isolationLevel);

            // Execute operation
            operation.execute(conn);

            // Commit transaction
            conn.commit();
            logger.debug("Transaction committed successfully");

        } catch (Exception e) {
            // Rollback on any error
            try {
                if (conn != null) {
                    conn.rollback();
                    logger.warn("Transaction rolled back due to error", e);
                }
            } catch (SQLException rollbackEx) {
                logger.error("Failed to rollback transaction", rollbackEx);
            }

            throw new DatabaseException(ErrorCode.DATABASE_TRANSACTION_FAILED,
                    "Transaction failed: " + e.getMessage(), e);

        } finally {
            // Restore original settings
            try {
                conn.setAutoCommit(originalAutoCommit);
                conn.setTransactionIsolation(originalIsolation);
            } catch (SQLException e) {
                logger.error("Failed to restore connection settings", e);
            }
        }
    }
}
