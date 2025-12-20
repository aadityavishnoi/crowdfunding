package com.crowdfunding.exception;

/**
 * Enumeration of error codes used throughout the application.
 * Provides standardized error identification for better error handling and
 * logging.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public enum ErrorCode {
    // Database errors (1000-1999)
    DATABASE_CONNECTION_FAILED(1001, "Failed to establish database connection"),
    DATABASE_QUERY_FAILED(1002, "Database query execution failed"),
    DATABASE_TRANSACTION_FAILED(1003, "Database transaction failed"),
    DATABASE_INITIALIZATION_FAILED(1004, "Database initialization failed"),

    // Authentication errors (2000-2999)
    AUTH_INVALID_CREDENTIALS(2001, "Invalid email or password"),
    AUTH_USER_NOT_FOUND(2002, "User not found"),
    AUTH_SESSION_EXPIRED(2003, "Session has expired"),
    AUTH_UNAUTHORIZED(2004, "Unauthorized access"),

    // Validation errors (3000-3999)
    VALIDATION_INVALID_INPUT(3001, "Invalid input provided"),
    VALIDATION_REQUIRED_FIELD(3002, "Required field is missing"),
    VALIDATION_EMAIL_FORMAT(3003, "Invalid email format"),
    VALIDATION_PASSWORD_WEAK(3004, "Password does not meet requirements"),
    VALIDATION_AMOUNT_INVALID(3005, "Invalid amount"),

    // Campaign errors (4000-4999)
    CAMPAIGN_NOT_FOUND(4001, "Campaign not found"),
    CAMPAIGN_NOT_APPROVED(4002, "Campaign is not approved"),
    CAMPAIGN_ALREADY_FUNDED(4003, "Campaign is already fully funded"),
    CAMPAIGN_CREATION_FAILED(4004, "Failed to create campaign"),

    // Donation errors (5000-5999)
    DONATION_FAILED(5001, "Donation processing failed"),
    DONATION_INVALID_AMOUNT(5002, "Invalid donation amount"),

    // General errors (9000-9999)
    GENERAL_ERROR(9001, "An unexpected error occurred"),
    RESOURCE_NOT_FOUND(9002, "Requested resource not found");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * Gets the numeric error code.
     * 
     * @return The error code
     */
    public int getCode() {
        return code;
    }

    /**
     * Gets the error message.
     * 
     * @return The error message
     */
    public String getMessage() {
        return message;
    }
}
