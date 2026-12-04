package com.cybercrime.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Simple SHA-256 based password hashing.
 * NOTE: For a real production system use a salted algorithm such as
 * BCrypt/Argon2. SHA-256 is used here to keep the project dependency-free
 * and easy to run inside Eclipse for academic / demo purposes.
 */
public class PasswordUtil {

    public static String hash(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainPassword.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Unable to hash password", e);
        }
    }

    public static boolean matches(String plainPassword, String hashedPassword) {
        return hash(plainPassword).equalsIgnoreCase(hashedPassword);
    }
}
