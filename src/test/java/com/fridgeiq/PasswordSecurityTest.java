
package com.fridgeiq;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordSecurityTest {

    private final PasswordEncoder encoder =
            new BCryptPasswordEncoder();

    @Test
    void passwordShouldBeHashed() {
        String password = "FridgeIQ@Test123!";
        String hashed = encoder.encode(password);

        assertNotEquals(password, hashed);
    }

    @Test
    void correctPasswordShouldMatch() {
        String password = "FridgeIQ@Test123!";
        String hashed = encoder.encode(password);

        assertTrue(encoder.matches(password, hashed));
    }

    @Test
    void incorrectPasswordShouldNotMatch() {
        String hashed =
                encoder.encode("FridgeIQ@Test123!");

        assertFalse(
                encoder.matches("WrongPassword123!", hashed));
    }

    @Test
    void samePasswordShouldGenerateDifferentHashes() {
        String password = "FridgeIQ@Test123!";

        String firstHash = encoder.encode(password);
        String secondHash = encoder.encode(password);

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void differentHashesShouldMatchOriginalPassword() {
        String password = "FridgeIQ@Test123!";

        String firstHash = encoder.encode(password);
        String secondHash = encoder.encode(password);

        assertTrue(encoder.matches(password, firstHash));
        assertTrue(encoder.matches(password, secondHash));
    }
}
