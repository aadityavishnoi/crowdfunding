package com.crowdfunding.exception;

/**
 * Exception thrown when database operations fail.
 * Extends AppException with specific error codes for database-related issues.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class DatabaseException extends AppException {

    /**
     * Constructs a new DatabaseException with the specified error code and message.
     * 
     * @param errorCode The specific database error code
     * @param message   Detailed error message
     */
    public DatabaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Constructs a new DatabaseException with the specified error code, message,
     * and cause.
     * 
     * @param errorCode The specific database error code
     * @param message   Detailed error message
     * @param cause     The underlying cause of the exception
     */
    public DatabaseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Constructs a new DatabaseException with a default error code and cause.
     * 
     * @param message Detailed error message
     * @param cause   The underlying cause of the exception
     */
    public DatabaseException(String message, Throwable cause) {
        this(ErrorCode.DATABASE_QUERY_FAILED, message, cause);
    }

    private ErrorCode errorCode;

    /**
     * Gets the error code associated with this exception.
     * 
     * @return The error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
