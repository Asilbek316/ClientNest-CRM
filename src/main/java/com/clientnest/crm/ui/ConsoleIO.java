package com.clientnest.crm.ui;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/** Reads and validates keyboard input; all console input/output goes through this class. */
public class ConsoleIO {
    /** Thrown when the input stream ends (Ctrl+D / end of a script). */
    public static class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public InputClosedException() { super("Input closed"); }
    }

    private final BufferedReader in;
    private final PrintStream out;
    private final Console console;

    public ConsoleIO() {
        this(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out, System.console());
    }

    public ConsoleIO(BufferedReader in, PrintStream out, Console console) {
        this.in = in;
        this.out = out;
        this.console = console;
    }

    public void println(String s) { out.println(s); }
    public void println() { out.println(); }
    public void print(String s) { out.print(s); out.flush(); }

    public void title(String s) {
        println();
        println("== " + s + " " + repeat('=', Math.max(3, 60 - s.length())));
    }

    public void ok(String s) { println("[OK] " + s); }
    public void error(String s) { println("[!] " + s); }

    public String line(String prompt) {
        print(prompt + ": ");
        try {
            String s = in.readLine();
            if (s == null) throw new InputClosedException();
            return s.trim();
        } catch (IOException e) {
            throw new InputClosedException();
        }
    }

    /** Password input without echo when a real console is available. */
    public String password(String prompt) {
        if (console != null) {
            char[] p = console.readPassword(prompt + ": ");
            if (p == null) throw new InputClosedException();
            return new String(p);
        }
        return line(prompt);
    }

    /** Asks until a whole number in [min, max] is typed. */
    public int number(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
                // asked again below
            }
            error("Enter a number from " + min + " to " + max + ".");
        }
    }

    /** Optional number: empty input returns null. */
    public Integer optionalNumber(String prompt) {
        while (true) {
            String s = line(prompt);
            if (s.isEmpty()) return null;
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                error("Enter a number, or leave it empty.");
            }
        }
    }

    /** Shows the current value in brackets; empty input keeps it. */
    public String edit(String prompt, String current) {
        String s = line(prompt + " [" + (current == null ? "" : current) + "]");
        return s.isEmpty() ? current : s;
    }

    public boolean confirm(String prompt) {
        String s = line(prompt + " (y/n)").toLowerCase();
        return s.equals("y") || s.equals("yes");
    }

    public void pause() { line("Press Enter to continue"); }

    public static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    public static String money(BigDecimal v) { return v == null ? "-" : String.format("%,.2f", v); }
}
