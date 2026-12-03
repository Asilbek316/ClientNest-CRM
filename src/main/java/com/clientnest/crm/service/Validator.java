package com.clientnest.crm.service;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Input validation rules shared by all services. */
public final class Validator {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9 ()-]{6,18}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$");

    private Validator() { }

    public static String text(String value, String field, int min, int max) {
        String v = value == null ? "" : value.trim();
        if (v.length() < min) throw new ValidationException(field + (min <= 1 ? " is required." : " must have at least " + min + " characters."));
        if (v.length() > max) throw new ValidationException(field + " must have at most " + max + " characters.");
        return v;
    }

    /** Contact information: a phone number (7-19 digits) or an e-mail address. */
    public static String contact(String value) {
        String v = value == null ? "" : value.trim();
        if (v.length() > 100 || !(PHONE.matcher(v).matches() || EMAIL.matcher(v).matches()))
            throw new ValidationException("Contact must be a phone number (e.g. +998901234567) or an e-mail address.");
        return v;
    }

    public static char credit(String value) {
        String v = value == null ? "" : value.trim().toUpperCase();
        if (v.length() != 1 || "ABCDE".indexOf(v.charAt(0)) < 0) throw new ValidationException("Credit must be A, B, C, D or E.");
        return v.charAt(0);
    }

    /**
     * Purchased product IDs, several IDs separated by commas. Spaces are removed, duplicates dropped,
     * the order is kept. Empty means no products. Returns the normalised text, e.g. "1,4,6".
     */
    public static String productIds(String value) {
        String v = value == null ? "" : value.replace(" ", "");
        if (v.isEmpty()) return "";
        if (!v.matches("[0-9]+(,[0-9]+)*")) throw new ValidationException("Product IDs must be numbers separated by commas, e.g. 1,4,6.");
        Set<String> unique = new LinkedHashSet<>();
        for (String p : v.split(",")) unique.add(String.valueOf(Integer.parseInt(p)));
        String joined = String.join(",", unique);
        if (joined.length() > 500) throw new ValidationException("Too many product IDs.");
        return joined;
    }

    public static BigDecimal amount(String value, String field) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return BigDecimal.ZERO;
        try {
            BigDecimal d = new BigDecimal(v).setScale(2, java.math.RoundingMode.HALF_UP);
            if (d.signum() < 0) throw new ValidationException(field + " cannot be negative.");
            if (d.precision() > 12) throw new ValidationException(field + " is too large.");
            return d;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number, e.g. 1250.50.");
        }
    }

    /** Password rule: 6-64 characters with at least one letter and one digit. */
    public static void password(String value) {
        if (value == null || value.length() < 6 || value.length() > 64)
            throw new ValidationException("Password must have 6-64 characters.");
        boolean letter = false, digit = false;
        for (char ch : value.toCharArray()) {
            if (Character.isLetter(ch)) letter = true;
            if (Character.isDigit(ch)) digit = true;
        }
        if (!letter || !digit) throw new ValidationException("Password must contain a letter and a digit.");
    }
}
