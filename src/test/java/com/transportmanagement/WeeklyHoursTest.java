package com.transportmanagement;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.transportmanagement.shared.domain.InvalidDataException;
import com.transportmanagement.shared.domain.WeeklyHours;
import com.transportmanagement.shared.domain.WeeklySlot;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeeklyHoursTest {

    @Test
    void sortsTheSlots() {
        WeeklySlot monday = slot(MONDAY, "06:00", "14:00");
        WeeklySlot friday = slot(FRIDAY, "06:00", "14:00");
        assertThat(new WeeklyHours(List.of(friday, monday)).slots()).containsExactly(monday, friday);
        assertThat(new WeeklyHours(List.of()).slots()).isEmpty();
    }

    @Test
    void slotsCanTouch() {
        new WeeklyHours(List.of(slot(MONDAY, "06:00", "14:00"), slot(MONDAY, "14:00", "22:00")));
        new WeeklyHours(List.of(slot(SUNDAY, "22:00", "06:00"), slot(MONDAY, "06:00", "14:00")));
        new WeeklyHours(List.of(DayOfWeek.values()).stream().map(day -> slot(day, "00:00", "00:00")).toList());
    }

    @Test
    void slotsCannotOverlap() {
        overlap(slot(MONDAY, "06:00", "14:00"), slot(MONDAY, "13:59", "22:00"));
        overlap(slot(MONDAY, "06:00", "14:00"), slot(MONDAY, "06:00", "14:00"));
        overlap(slot(MONDAY, "00:00", "00:00"), slot(MONDAY, "10:00", "11:00"));
    }

    @Test
    void theNightOfSundayReachesMonday() {
        overlap(slot(SUNDAY, "22:00", "06:00"), slot(MONDAY, "05:00", "14:00"));
    }

    private static void overlap(WeeklySlot... slots) {
        assertThatThrownBy(() -> new WeeklyHours(List.of(slots)))
                .isInstanceOfSatisfying(InvalidDataException.class,
                        e -> assertThat(e.getCode()).isEqualTo("OVERLAPPING_HOURS"));
    }

    private static WeeklySlot slot(DayOfWeek day, String from, String to) {
        return new WeeklySlot(day, LocalTime.parse(from), LocalTime.parse(to));
    }
}
