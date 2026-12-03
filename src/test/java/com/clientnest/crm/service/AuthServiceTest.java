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

    @Before public void setUp() { store = InMemoryStore.sample(); }

    static String message(Runnable r) {
        try {
            r.run();
        } catch (RuntimeException e) {
            return e.getMessage();
        }
        fail("expected an exception");
        return null;
    }

    @Test public void eachRoleLogsIn() {
        assertEquals(Role.ADMIN, store.admin().getRole());
        Session e = store.liWei();
        assertEquals(Role.EMPLOYEE, e.getRole());
        assertEquals(1, e.employeeId());
        assertEquals("Li Wei", e.getName());
        assertEquals(1, store.zhang().customerId());
    }

    @Test public void wrongPasswordUnknownIdAndWrongRoleGiveSameMessage() {
        assertEquals("Wrong ID or password.", message(() -> store.login(Role.ADMIN, "admin", "nope123")));
        assertEquals("Wrong ID or password.", message(() -> store.login(Role.EMPLOYEE, "99", "liwei123")));
        assertEquals("Wrong ID or password.", message(() -> store.login(Role.EMPLOYEE, "abc", "liwei123")));
        // customer #1 exists, but the employee password of employee #1 is not the customer's password
        assertEquals("Wrong ID or password.", message(() -> store.login(Role.CUSTOMER, "1", "liwei123")));
        assertEquals("Enter ID and password.", message(() -> store.login(Role.CUSTOMER, " ", "x")));
    }

    @Test public void lockBlocksEveryFunctionUntilUnlocked() {
        Session admin = store.admin();
        AuthService auth = store.auth();
        auth.lock(admin);
        assertTrue(admin.isLocked());
        CustomerService cs = new CustomerService(store.customerDao, store.employeeDao, store.productDao, store.feedbackDao);
        assertTrue(message(() -> cs.searchCustomers(admin, "")).contains("locked"));
        assertFalse(auth.unlock(admin, "wrong"));
        assertTrue(auth.unlock(admin, "admin123"));
        assertEquals(1, cs.searchCustomers(admin, "").size());
    }

    @Test(expected = AccessDeniedException.class) public void onlyAdminCanLock() {
        store.auth().lock(store.liWei());
    }

    @Test public void customerChangesPassword() {
        store.auth().changePassword(store.zhang(), "zhang123", "newpass9", "newpass9");
        assertTrue(PasswordHasher.verify("newpass9", store.customers.get(1).getPasswordHash()));
        assertEquals(1, store.login(Role.CUSTOMER, "1", "newpass9").customerId());
    }

    @Test public void changePasswordChecksOldAndConfirmation() {
        Session me = store.zhang();
        assertEquals("Current password is wrong.", message(() -> store.auth().changePassword(me, "bad", "newpass9", "newpass9")));
        assertEquals("The two new passwords do not match.", message(() -> store.auth().changePassword(me, "zhang123", "newpass9", "newpass8")));
        assertEquals("New password must differ from the current one.", message(() -> store.auth().changePassword(me, "zhang123", "zhang123", "zhang123")));
    }

    @Test(expected = AccessDeniedException.class) public void employeeCannotUseCustomerPasswordFunction() {
        store.auth().changePassword(store.liWei(), "liwei123", "newpass9", "newpass9");
    }
}
