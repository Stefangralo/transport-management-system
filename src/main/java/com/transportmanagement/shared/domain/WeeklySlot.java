package com.transportmanagement.shared.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

/**
 * Some hours of a day of the week, in local time.
 *
 * @param to when it is not after {@code from}, the slot ends on the next day: 22:00 to 06:00 is a night,
 *           and 00:00 to 00:00 a whole day
 */
public record WeeklySlot(DayOfWeek day, LocalTime from, LocalTime to) {

    private static final int MINUTES_IN_DAY = 24 * 60;

    /** Minutes from Monday at 00:00. */
    int start() {
        return day.ordinal() * MINUTES_IN_DAY + minutes(from);
    }

    /** Minutes from the same Monday, so a Sunday night ends after the week does. */
    int end() {
        int length = minutes(to) - minutes(from);
        return start() + (length > 0 ? length : length + MINUTES_IN_DAY);
    }

    private static int minutes(LocalTime time) {
        return (int) Duration.between(LocalTime.MIDNIGHT, time).toMinutes();
    }
}
