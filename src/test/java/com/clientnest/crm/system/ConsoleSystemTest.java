package com.clientnest.crm.system;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.clientnest.crm.Main;
import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.ui.ConsoleIO;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import org.junit.Before;
import org.junit.Test;

/** End-to-end tests: typed input -> the real menus -> MySQL -> printed output. */
public class ConsoleSystemTest {
    private ConnectionFactory db;

    @Before public void setUp() { db = TestDatabase.fresh(); }

    private String session(String... lines) {
        StringBuilder in = new StringBuilder();
        for (String l : lines) in.append(l).append('\n');
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, "UTF-8")) {
            ConsoleIO io = new ConsoleIO(new BufferedReader(new StringReader(in.toString())), out, null);
            new Main(io, db).run();
            return bytes.toString("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    // Login screen input: role (1 admin, 2 employee, 3 customer), ID / username, password. 0 = exit.

    @Test public void wrongPasswordThenAdminCustomerLifecycle() {
        String out = session(
                "1", "admin", "bad", "1", "admin", "admin123",
                "1", "Test Person", "+998900000077", "Tashkent", "b", "2,4", "2026-11-20 10:00", "2", "1200", "test1234",
                "4", "Test",
                "2", "7", "", "", "Fergana", "", "-", "", "", "",
                "4", "Fergana",
                "5", "7",
                "3", "7", "y",
                "4", "Test",
                "0", "3", "7", "test1234", "0");
        assertTrue(out.contains("[!] Wrong ID or password."));
        assertTrue(out.contains("[OK] Customer #7 added. The customer logs in with ID 7."));
        assertTrue(out.contains("#2 Aziza Karimova"));
        assertTrue(out.contains("[OK] Customer #7 updated."));
        assertTrue(out.contains("Fergana"));
        assertTrue(out.contains("(no records)"));
        assertTrue(out.contains("Accumulated consumption amount: 1,200.00"));
        assertTrue(out.contains("[OK] Customer deleted."));
        assertTrue(out.contains("Goodbye."));
    }

    @Test public void invalidInputIsReportedAndMenuContinues() {
        String out = session("1", "admin", "admin123",
                "1", "A", "123", "x", "", "", "", "", "", "", "p",
                "1", "Bob Test", "+998900000088", "x", "", "1,99", "", "", "", "pass1234",
                "9", "abc", "5", "99",
                "0", "0");
        assertTrue(out.contains("[!] Name must have at least 2 characters."));
        assertTrue(out.contains("[!] Product #99 does not exist."));
        assertTrue(out.contains("[!] Enter a number from 0 to 8."));
        assertTrue(out.contains("[!] Customer #99 does not exist."));
        assertTrue(out.contains("Goodbye."));
    }

    @Test public void lockAndUnlock() {
        String out = session("1", "admin", "admin123", "8", "wrong1", "admin123", "6", "scanner", "0", "0");
        assertTrue(out.contains("SYSTEM LOCKED"));
        assertTrue(out.contains("[!] Wrong password (1/3)."));
        assertTrue(out.contains("[OK] Unlocked."));
        assertTrue(out.contains("Barcode Scanner X2"));
    }

    @Test public void threeWrongUnlocksLogOut() {
        String out = session("1", "admin", "admin123", "8", "a", "b", "c", "0");
        assertTrue(out.contains("Too many wrong passwords. You have been logged out."));
        assertTrue(out.contains("Goodbye."));
    }

    @Test public void employeeUpdatesPlanProgress() {
        String out = session("2", "1", "liwei123",
                "1", "3",
                "4", "3", "3",
                "4", "1", "2",
                "4", "5", "1",
                "2", "0", "0");
        assertTrue(out.contains("Department    : Sales"));
        assertTrue(out.contains("Current plan  : #3"));
        assertTrue(out.contains("Wang Fang"));
        assertTrue(out.contains("[OK] Plan #3 is now Done"));
        assertTrue(out.contains("[OK] Plan #1 is now In progress."));
        assertTrue(out.contains("[!] Plan #5 is not in your work plan."));
        assertTrue(out.contains("Plans done          : 2 of 3 (67%)"));
    }

    @Test public void customerFunctions() {
        String out = session("3", "1", "zhang123",
                "1", "2",
                "3", "4", "The scanner is very fast.",
                "4", "zhang123", "zhang999", "zhang999",
                "0",
                "3", "1", "zhang123",
                "3", "1", "zhang999", "0", "0");
        assertTrue(out.contains("Credit        : A"));
        assertTrue(out.contains("Contact       : +8613800000001"));
        assertTrue(out.contains("Annual Support Plan"));
        assertTrue(out.contains("Latest consumption time       : 2026-09-12 14:00"));
        assertTrue(out.contains("Accumulated consumption amount: 4,350.00"));
        assertTrue(out.contains("Feedback #4 was submitted"));
        assertTrue(out.contains("[OK] Password changed."));
        assertTrue(out.contains("[!] Wrong ID or password."));
        assertFalse(out.contains("Database error"));
    }
}
