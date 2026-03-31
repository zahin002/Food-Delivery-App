package com.fooddelivery.util;

/**
 * Utility class for common input validation checks.
 * Keeps validation logic in one place rather than scattered across services.
 */
public class ValidationUtil {

    /**
     * Checks that a string is not null or blank.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Basic email format check.
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }

    /**
     * Password must be at least 6 characters.
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Price must be a positive number.
     */
    public static boolean isValidPrice(double price) {
        return price > 0;
    }
}