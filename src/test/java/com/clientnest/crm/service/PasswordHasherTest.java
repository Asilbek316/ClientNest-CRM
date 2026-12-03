package com.clientnest.crm.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.clientnest.crm.util.PasswordHasher;
import org.junit.Test;

public class PasswordHasherTest {
    @Test public void verifiesCorrectPassword() {
        String h = PasswordHasher.hash("admin123");
        assertTrue(PasswordHasher.verify("admin123", h));
        assertFalse(PasswordHasher.verify("admin124", h));
    }

    @Test public void sameTextGivesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("admin123"), PasswordHasher.hash("admin123"));
    }

    @Test public void rejectsMalformedHash() {
        assertFalse(PasswordHasher.verify("x", "plain-text"));
        assertFalse(PasswordHasher.verify("x", null));
    }
}
