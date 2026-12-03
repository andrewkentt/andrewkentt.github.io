package com.example.fisherinventoryapp;

import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordHasherTest {

    @Test
    public void correctPasswordIsAccepted() {

        String hash = PasswordHasher.hashPassword("TestPassword123");

        assertTrue(
                PasswordHasher.verifyPassword(
                        "TestPassword123", hash
                )
        );
    }

    @Test
    public void incorrectPasswordIsRejected() {

        String hash = PasswordHasher.hashPassword("TestPassword123");

        assertFalse(
                PasswordHasher.verifyPassword(
                        "WrongPassword", hash
                )
        );
    }

    @Test
    public void samePasswordProducesDifferentHashes() {

        String firstHash =
                PasswordHasher.hashPassword("TestPassword123");

        String secondHash =
                PasswordHasher.hashPassword("TestPassword123");

        // Random salts should produce different hashes
        assertNotEquals(firstHash, secondHash);

        // Both hashes should still verify correctly
        assertTrue(
                PasswordHasher.verifyPassword(
                        "TestPassword123", firstHash
                )
        );

        assertTrue(
                PasswordHasher.verifyPassword(
                        "TestPassword123", secondHash
                )
        );
    }

    @Test
    public void invalidStoredHashesAreRejected() {

        assertFalse(
                PasswordHasher.verifyPassword("TestPassword123", null)
        );

        assertFalse(
                PasswordHasher.verifyPassword(
                        "TestPassword123", "invalid_hash"
                )
        );

        assertFalse(
                PasswordHasher.verifyPassword(
                        "TestPassword123", ""
                )
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyPasswordIsRejected() {
        PasswordHasher.hashPassword("");
    }
}
