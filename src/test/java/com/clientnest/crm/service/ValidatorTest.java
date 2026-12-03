package com.clientnest.crm.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ValidatorTest {
    @Test public void acceptsValidPhones() {
        assertEquals("+998901112233", Validator.phone(" +998901112233 "));
        assertEquals("025-8888 1234", Validator.phone("025-8888 1234"));
    }

    @Test(expected = ValidationException.class) public void rejectsShortPhone() { Validator.phone("12345"); }

    @Test(expected = ValidationException.class) public void rejectsPhoneWithLetters() { Validator.phone("+99890abc2233"); }

    @Test public void emptyEmailMeansNone() { assertNull(Validator.email("  ")); }

    @Test(expected = ValidationException.class) public void rejectsBadEmail() { Validator.email("name@host"); }

    @Test public void creditRatingIsUpperCased() { assertEquals('B', Validator.creditRating("b")); }

    @Test(expected = ValidationException.class) public void rejectsCreditRatingOutsideAtoE() { Validator.creditRating("F"); }

    @Test public void trimsText() { assertEquals("Li Wei", Validator.text("  Li Wei ", "Name", 2, 60)); }

    @Test(expected = ValidationException.class) public void rejectsTooLongText() { Validator.text("abcdef", "Name", 1, 5); }

    @Test(expected = ValidationException.class) public void passwordNeedsDigit() { Validator.password("abcdefg"); }

    @Test(expected = ValidationException.class) public void passwordNeedsSixChars() { Validator.password("ab1"); }

    @Test public void goodPasswordPasses() { Validator.password("secret1"); }

    @Test(expected = ValidationException.class) public void usernameNoSpaces() { Validator.username("li wei"); }
}
