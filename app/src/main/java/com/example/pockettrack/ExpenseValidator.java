package com.example.pockettrack;

/**
 * Validation rules for the expense form. Plain Java (no Android classes),
 * so the rules can be unit-tested on the computer without an emulator.
 */
public final class ExpenseValidator {

    public static final long MAX_AMOUNT = 10_000_000L;

    private ExpenseValidator() { }

    /** Returns an error message for the amount text, or null when it is valid. */
    public static String checkAmount(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Amount is required";
        }
        long amount;
        try {
            amount = Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return "Enter a valid whole number";
        }
        if (amount <= 0) {
            return "Enter an amount greater than 0";
        }
        if (amount > MAX_AMOUNT) {
            return "Amount cannot exceed PKR 10,000,000";
        }
        return null;
    }

    /** Dates are yyyy-MM-dd, so comparing the strings compares the dates. */
    public static String checkDate(String isoDate, String todayIso) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "Date is required";
        }
        if (isoDate.compareTo(todayIso) > 0) {
            return "Date cannot be in the future";
        }
        return null;
    }
}
