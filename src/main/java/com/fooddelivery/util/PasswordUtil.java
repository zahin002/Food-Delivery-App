package com.fooddelivery.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for hashing and verifying passwords.
 * Uses SHA-256 — simple and sufficient for a project of this scope.
 *
 * In a production system you would use BCrypt, but SHA-256
 * demonstrates the concept clearly for OOP purposes.
 */
public class PasswordUtil {

    /**
     * Hashes a plain-text password using SHA-256.
     * @param plainText the raw password
     * @return hex-encoded hash string
     */
    public static String hash(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainText.getBytes());

            // Convert bytes to hex string
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Checks if a plain-text password matches a stored hash.
     * @param plainText the raw password entered by user
     * @param hash      the stored hash to compare against
     * @return true if they match
     */
    public static boolean verify(String plainText, String hash) {
        return hash(plainText).equals(hash);
    }
}