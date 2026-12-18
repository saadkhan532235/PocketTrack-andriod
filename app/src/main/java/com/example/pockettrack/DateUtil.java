package com.example.pockettrack;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Dates are stored in the database as yyyy-MM-dd so they sort and filter correctly. */
public class DateUtil {

    private static final String ISO = "yyyy-MM-dd";

    private static String iso(Calendar c) {
        return new SimpleDateFormat(ISO, Locale.US).format(c.getTime());
    }

    public static String todayIso() {
        return iso(Calendar.getInstance());
    }

    public static String monthStartIso() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        return iso(c);
    }

    public static String monthEndIso() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        return iso(c);
    }

    public static String daysAgoIso(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -days);
        return iso(c);
    }

    public static String monthLabel() {
        return new SimpleDateFormat("MMMM yyyy", Locale.US).format(new Date());
    }

    /** "2026-10-28" becomes "28 Oct 2026" for display. */
    public static String formatDate(String isoDate) {
        try {
            Date d = new SimpleDateFormat(ISO, Locale.US).parse(isoDate);
            return new SimpleDateFormat("d MMM yyyy", Locale.US).format(d);
        } catch (ParseException | RuntimeException e) {
            return isoDate;
        }
    }

    /** The Material date picker returns UTC milliseconds. */
    public static String isoFromUtcMillis(long millis) {
        SimpleDateFormat f = new SimpleDateFormat(ISO, Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(millis));
    }
}
