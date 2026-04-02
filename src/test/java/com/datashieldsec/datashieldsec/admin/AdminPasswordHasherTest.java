package com.datashieldsec.datashieldsec.admin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminPasswordHasherTest {

    private final AdminPasswordHasher adminPasswordHasher = new AdminPasswordHasher();

    @Test
    void encodeCreatesMatchingHash() {
        String hash = adminPasswordHasher.encode("Admin@12345");

        assertTrue(adminPasswordHasher.matches("Admin@12345", hash));
        assertFalse(adminPasswordHasher.matches("WrongPassword", hash));
    }

    @Test
    void encodeUsesUniqueSaltPerPassword() {
        String firstHash = adminPasswordHasher.encode("Admin@12345");
        String secondHash = adminPasswordHasher.encode("Admin@12345");

        assertNotEquals(firstHash, secondHash);
    }
}
