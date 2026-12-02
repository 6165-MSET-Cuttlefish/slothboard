package com.acmerobotics.dashboard;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Reads logcat's threadtime stamps, which carry no year. The year is taken from the clock when
 * each line is read, never once at startup: a Control Hub boots in 1969 and jumps to the real date
 * when a Driver Station connects, and a year fixed before the jump dates every later line 1969.
 */
public final class LogcatTimestamps {
    private LogcatTimestamps() {}

    /**
     * @param date logcat's {@code MM-dd}
     * @param time logcat's {@code HH:mm:ss.SSS}
     * @param nowMs the clock as the line is read
     * @return the stamp in the year that puts it nearest {@code nowMs}, or {@code nowMs} if it
     *     doesn't parse
     */
    public static long toMillis(String date, String time, long nowMs, TimeZone zone) {
        Calendar now = Calendar.getInstance(zone, Locale.US);
        now.setTimeInMillis(nowMs);
        int year = now.get(Calendar.YEAR);
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        format.setTimeZone(zone);
        format.setLenient(false);
        long best = nowMs;
        long bestGap = Long.MAX_VALUE;
        // A line stamped 12-31 and read on 01-01 belongs to last year, so the neighbours are tried.
        for (int y = year - 1; y <= year + 1; y++) {
            try {
                Date parsed = format.parse(y + "-" + date + " " + time);
                if (parsed == null) {
                    continue;
                }
                long gap = Math.abs(parsed.getTime() - nowMs);
                if (gap < bestGap) {
                    bestGap = gap;
                    best = parsed.getTime();
                }
            } catch (ParseException e) {
                // 02-29 in a year without one, or not a stamp at all.
            }
        }
        return best;
    }
}
