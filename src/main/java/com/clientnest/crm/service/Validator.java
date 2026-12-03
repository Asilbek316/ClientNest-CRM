package com.clientnest.crm.service;

import java.util.regex.Pattern;

/** Input validation rules shared by all services. */
public final class Validator {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9 ()-]{6,18}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");

    private Validator() { }

    public static String text(String value, String field, int min, int max) {
        String v = value == null ? "" : value.trim();
        if (v.length() < min) throw new ValidationException(field + (min <= 1 ? " is required." : " must have at least " + min + " characters."));
        if (v.length() > max) throw new ValidationException(field + " must have at most " + max + " characters.");
        return v;
    }

    public static String phone(String value) {
        String v = value == null ? "" : value.trim();
        if (!PHONE.matcher(v).matches()) throw new ValidationException("Phone must contain 7-19 digits (e.g. +998901234567).");
        return v;
    }

    /** Optional e-mail: empty means none. */
    public static String email(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return null;
        if (v.length() > 100 || !EMAIL.matcher(v).matches()) throw new ValidationException("E-mail address is not valid.");
        return v;
    }

    public static char creditRating(String value) {
        String v = value == null ? "" : value.trim().toUpperCase();
        if (v.length() != 1 || "ABCDE".indexOf(v.charAt(0)) < 0) throw new ValidationException("Credit rating must be A, B, C, D or E.");
        return v.charAt(0);
    }

    public static String username(String value) {
        String v = value == null ? "" : value.trim();
        if (!USERNAME.matcher(v).matches()) throw new ValidationException("Username: 3-30 letters, digits, '_' or '.'.");
        return v;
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
