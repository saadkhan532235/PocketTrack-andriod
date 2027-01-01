package com.example.pockettrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DateUtilTest {

    @Test
    public void formatDate_showsReadableDate() {
        assertEquals("28 Oct 2026", DateUtil.formatDate("2026-10-28"));
    }

    @Test
    public void formatDate_badInput_doesNotCrash() {
        assertEquals("not-a-date", DateUtil.formatDate("not-a-date"));
    }

    @Test
    public void isoFromUtcMillis_zeroIsEpochDay() {
        assertEquals("1970-01-01", DateUtil.isoFromUtcMillis(0L));
    }

    @Test
    public void today_isInsideThisMonth() {
        String today = DateUtil.todayIso();
        assertTrue(DateUtil.monthStartIso().compareTo(today) <= 0);
        assertTrue(DateUtil.monthEndIso().compareTo(today) >= 0);
    }

    @Test
    public void daysAgo_zeroIsToday() {
        assertEquals(DateUtil.todayIso(), DateUtil.daysAgoIso(0));
    }
}
