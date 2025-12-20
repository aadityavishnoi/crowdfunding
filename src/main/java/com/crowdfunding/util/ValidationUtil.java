package com.crowdfunding.util;

import com.crowdfunding.exception.ValidationException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ValidationUtil {
    public static void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Invalid email format");
        }
    }

    public static void validateAmount(double amount) throws ValidationException {
        if (amount <= 0) {
            throw new ValidationException("Amount must be positive");
        }
        if (amount > 1000000) {
            throw new ValidationException("Amount exceeds maximum limit");
        }
    }

    public static void validateString(String str, String fieldName, int minLength, int maxLength) throws ValidationException {
        if (str == null || str.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
        if (str.length() < minLength) {
            throw new ValidationException(fieldName + " must be at least " + minLength + " characters");
        }
        if (str.length() > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters");
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }
}
