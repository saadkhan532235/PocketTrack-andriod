package com.example.pockettrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ExpenseValidatorTest {

    @Test
    public void emptyAmount_isRejected() {
        assertEquals("Amount is required", ExpenseValidator.checkAmount(""));
    }

    @Test
    public void zeroAmount_isRejected() {
        assertEquals("Enter an amount greater than 0", ExpenseValidator.checkAmount("0"));
    }

    @Test
    public void textAmount_isRejected() {
        assertNotNull(ExpenseValidator.checkAmount("abc"));
    }

    @Test
    public void tooLargeAmount_isRejected() {
        assertNotNull(ExpenseValidator.checkAmount("10000001"));
    }

    @Test
    public void normalAmount_isAccepted() {
        assertNull(ExpenseValidator.checkAmount("500"));
    }

    @Test
    public void futureDate_isRejected() {
        assertEquals("Date cannot be in the future",
                ExpenseValidator.checkDate("2027-01-10", "2027-01-02"));
    }

    @Test
    public void todayDate_isAccepted() {
        assertNull(ExpenseValidator.checkDate("2027-01-02", "2027-01-02"));
    }
}
