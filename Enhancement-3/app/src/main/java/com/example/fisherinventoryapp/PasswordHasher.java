package com.example.fisherinventoryapp;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2_sha256";
    private static final int ITERATIONS = 600000;
    private static final int SALT_SIZE = 16;
    private static final int HASH_BITS = 256;

    private PasswordHasher() {
    }

    // Create a salted password hash for storage
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        byte[] salt = new byte[SALT_SIZE];
        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveKey(password, salt, ITERATIONS);

        return PREFIX + "$" + ITERATIONS + "$"
                + toHex(salt) + "$" + toHex(hash);
    }

    // Compare a password with its saved hash
    public static boolean verifyPassword(
            String password, String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);

        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 1 || iterations > 1000000) {
                return false;
            }

            byte[] salt = fromHex(parts[2]);
            byte[] expected = fromHex(parts[3]);

            if (salt.length != SALT_SIZE || expected.length != 32) {
                return false;
            }

            byte[] actual = deriveKey(
                    password, salt, iterations
            );

            return MessageDigest.isEqual(expected, actual);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isHashed(String storedPassword) {
        return storedPassword != null
                && storedPassword.startsWith(PREFIX + "$");
    }

    private static byte[] deriveKey(
            String password, byte[] salt, int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                HASH_BITS
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Password hashing is unavailable.", e
            );
        } finally {
            spec.clearPassword();
        }
    }

    private static String toHex(byte[] data) {
        StringBuilder result = new StringBuilder();

        for (byte value : data) {
            result.append(Character.forDigit((value >> 4) & 15, 16));
            result.append(Character.forDigit(value & 15, 16));
        }

        return result.toString();
    }

    private static byte[] fromHex(String text) {
        if (text.length() % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex.");
        }

        byte[] result = new byte[text.length() / 2];

        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(text.charAt(i * 2), 16);
            int low = Character.digit(text.charAt(i * 2 + 1), 16);

            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hex.");
            }

            result[i] = (byte) ((high << 4) | low);
        }

        return result;
    }
}
