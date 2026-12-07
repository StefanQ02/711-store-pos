package com.team2.pos.viewmodel;

import java.util.Calendar;

/** The choices on the Reports screen. Converts a choice into a [from, to) time range in epoch millis. */
public enum ReportPeriod {
    TODAY("Today"),
    THIS_WEEK("This week"),
    THIS_MONTH("This month");

    public final String label;

    ReportPeriod(String label) {
        this.label = label;
    }

    /** Start of the period (inclusive). Weeks start on Monday. */
    public long fromMillis() {
        Calendar c = startOfToday();
        if (this == THIS_WEEK) {
            int daysSinceMonday = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Mon=0 ... Sun=6
            c.add(Calendar.DAY_OF_YEAR, -daysSinceMonday);
        } else if (this == THIS_MONTH) {
            c.set(Calendar.DAY_OF_MONTH, 1);
        }
        return c.getTimeInMillis();
    }

    /** End of the period (exclusive) = the start of the next period. */
    public long toMillis() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(fromMillis());
        if (this == TODAY) c.add(Calendar.DAY_OF_YEAR, 1);
        else if (this == THIS_WEEK) c.add(Calendar.WEEK_OF_YEAR, 1);
        else c.add(Calendar.MONTH, 1);
        return c.getTimeInMillis();
    }

    private static Calendar startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }
}
