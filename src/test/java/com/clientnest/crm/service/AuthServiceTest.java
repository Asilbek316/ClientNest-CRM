package com.clientnest.crm.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.clientnest.crm.model.Role;
import com.clientnest.crm.util.PasswordHasher;
import org.junit.Before;
import org.junit.Test;

public class AuthServiceTest {
    private InMemoryStore store;
    private AuthService auth;

    @Before public void setUp() {
        store = InMemoryStore.sample();
        auth = new AuthService(store.accountDao);
    }

    @Test public void loginReturnsRole() {
        assertEquals(Role.ADMIN, auth.login("admin", "admin123").getRole());
        assertEquals(Role.EMPLOYEE, auth.login("liwei", "liwei123").getRole());
        assertEquals(Role.CUSTOMER, auth.login("zhangmin", "zhang123").getRole());
    }

    @Test public void wrongPasswordAndUnknownUserGiveSameMessage() {
        String a = message(() -> auth.login("admin", "nope1234"));
        String b = message(() -> auth.login("ghost", "nope1234"));
        assertEquals("Wrong username or password.", a);
        assertEquals(a, b);
    }

    @Test public void lockBlocksEveryFunctionUntilUnlocked() {
        Session s = auth.login("admin", "admin123");
        auth.lock(s);
        assertTrue(s.isLocked());
        try {
            s.require(Role.ADMIN);
            fail("locked session must be refused");
        } catch (AccessDeniedException expected) {
            // ok
        }
        assertFalse(auth.unlock(s, "wrong1"));
        assertTrue(s.isLocked());
        assertTrue(auth.unlock(s, "admin123"));
        s.require(Role.ADMIN);
    }

    @Test(expected = AccessDeniedException.class) public void onlyAdminCanLock() {
        auth.lock(auth.login("liwei", "liwei123"));
    }

    @Test public void customerChangesPassword() {
        Session s = auth.login("zhangmin", "zhang123");
        auth.changePassword(s, "zhang123", "newpass9", "newpass9");
        assertTrue(PasswordHasher.verify("newpass9", store.accounts.get("zhangmin").getPasswordHash()));
        auth.login("zhangmin", "newpass9");
    }

    @Test public void changePasswordChecksOldAndConfirmation() {
        Session s = auth.login("zhangmin", "zhang123");
        assertEquals("Current password is wrong.", message(() -> auth.changePassword(s, "bad", "newpass9", "newpass9")));
        assertEquals("The two new passwords do not match.", message(() -> auth.changePassword(s, "zhang123", "newpass9", "newpass8")));
        assertEquals("Password must contain a letter and a digit.", message(() -> auth.changePassword(s, "zhang123", "abcdefgh", "abcdefgh")));
    }

    @Test(expected = AccessDeniedException.class) public void adminCannotUseCustomerPasswordFunction() {
        auth.changePassword(auth.login("admin", "admin123"), "admin123", "admin999", "admin999");
    }

    static String message(Runnable r) {
        try {
            r.run();
        } catch (RuntimeException e) {
            return e.getMessage();
        }
        fail("expected an exception");
        return null;
    }
}
