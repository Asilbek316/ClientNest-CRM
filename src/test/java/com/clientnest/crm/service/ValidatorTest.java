package com.clientnest.crm.service;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import org.junit.Test;

public class ValidatorTest {
    @Test public void contactAcceptsPhoneOrEmail() {
        assertEquals("+998901112233", Validator.contact(" +998901112233 "));
        assertEquals("025-8888 1234", Validator.contact("025-8888 1234"));
        assertEquals("liu@example.com", Validator.contact("liu@example.com"));
    }

    @Test(expected = ValidationException.class) public void rejectsShortPhone() { Validator.contact("12345"); }

    @Test(expected = ValidationException.class) public void rejectsBadEmail() { Validator.contact("name@host"); }

    @Test public void creditIsUpperCased() { assertEquals('B', Validator.credit("b")); }

    @Test(expected = ValidationException.class) public void rejectsCreditOutsideAtoE() { Validator.credit("F"); }

    @Test public void productIdsAreNormalised() {
        assertEquals("1,4,6", Validator.productIds(" 1, 4 ,6,4 "));
        assertEquals("", Validator.productIds(""));
        assertEquals("3", Validator.productIds("03"));
    }

    @Test(expected = ValidationException.class) public void rejectsBadProductIds() { Validator.productIds("1;2"); }

    @Test public void amountDefaultsToZeroAndRounds() {
        assertEquals(BigDecimal.ZERO, Validator.amount("", "Amount"));
        assertEquals(new BigDecimal("12.35"), Validator.amount("12.345", "Amount"));
    }

    @Test(expected = ValidationException.class) public void rejectsNegativeAmount() { Validator.amount("-1", "Amount"); }

    @Test(expected = ValidationException.class) public void rejectsTextAmount() { Validator.amount("abc", "Amount"); }

    @Test public void trimsText() { assertEquals("Li Wei", Validator.text("  Li Wei ", "Name", 2, 60)); }

    @Test(expected = ValidationException.class) public void rejectsTooLongText() { Validator.text("abcdef", "Name", 1, 5); }

    @Test(expected = ValidationException.class) public void passwordNeedsDigit() { Validator.password("abcdefg"); }

    @Test(expected = ValidationException.class) public void passwordNeedsSixChars() { Validator.password("ab1"); }

    @Test public void goodPasswordPasses() { Validator.password("secret1"); }
}
