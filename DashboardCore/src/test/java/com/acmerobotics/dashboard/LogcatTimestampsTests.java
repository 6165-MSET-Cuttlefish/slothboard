package com.acmerobotics.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

public class LogcatTimestampsTests {
    private static final TimeZone ZONE = TimeZone.getTimeZone("America/Los_Angeles");

    private static long at(int year, int month, int day, int hour, int minute, int second) {
        Calendar c = Calendar.getInstance(ZONE, Locale.US);
        c.clear();
        c.set(year, month - 1, day, hour, minute, second);
        return c.getTimeInMillis();
    }

    @Test
    public void aLineReadAfterTheClockJumpedFrom1969IsDatedThisYear() {
        long now = at(2026, 12, 1, 16, 0, 5);
        assertEquals(
                at(2026, 12, 1, 16, 0, 4) + 250,
                LogcatTimestamps.toMillis("12-01", "16:00:04.250", now, ZONE));
    }

    @Test
    public void aLineFromBeforeMidnightReadOnNewYearsDayIsLastYears() {
        long now = at(2027, 1, 1, 0, 0, 2);
        assertEquals(
                at(2026, 12, 31, 23, 59, 59),
                LogcatTimestamps.toMillis("12-31", "23:59:59.000", now, ZONE));
    }

    @Test
    public void aLineWhileTheClockStillReads1969KeepsThatYear() {
        long now = at(1969, 12, 31, 16, 1, 0);
        assertEquals(
                at(1969, 12, 31, 16, 0, 30),
                LogcatTimestamps.toMillis("12-31", "16:00:30.000", now, ZONE));
    }

    @Test
    public void whatIsNotAStampIsDatedNow() {
        long now = at(2026, 12, 1, 16, 0, 5);
        assertEquals(now, LogcatTimestamps.toMillis("--------", "beginning", now, ZONE));
        assertEquals(now, LogcatTimestamps.toMillis("13-45", "99:00:00.000", now, ZONE));
    }
}
