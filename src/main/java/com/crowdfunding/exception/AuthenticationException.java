package com.crowdfunding.exception;

/**
 * Exception thrown when authentication or authorization fails.
 * Used for login failures, session issues, and unauthorized access attempts.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class AuthenticationException extends AppException {

    private ErrorCode errorCode;

    /**
     * Constructs a new AuthenticationException with the specified error code and
     * message.
     * 
     * @param errorCode The specific authentication error code
     * @param message   Detailed error message
     */
    public AuthenticationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Constructs a new AuthenticationException with a default error code.
     * 
     * @param message Detailed error message
     */
    public AuthenticationException(String message) {
        this(ErrorCode.AUTH_INVALID_CREDENTIALS, message);
    }

    /**
     * Gets the error code associated with this exception.
     * 
     * @return The error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
