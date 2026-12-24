package com.transportmanagement.shared.domain;

import java.util.Comparator;
import java.util.List;

/** A timetable that repeats every week. Its slots are sorted and never overlap; without slots it is always closed. */
public record WeeklyHours(List<WeeklySlot> slots) {

    private static final int MINUTES_IN_WEEK = 7 * 24 * 60;

    public WeeklyHours {
        slots = slots.stream().sorted(Comparator.comparingInt(WeeklySlot::start)).toList();
        for (int i = 0; i < slots.size(); i++) {
            boolean last = i == slots.size() - 1;
            // The week is a circle: the slot after the last one is the first one, a week later.
            int nextStart = last ? slots.getFirst().start() + MINUTES_IN_WEEK : slots.get(i + 1).start();
            if (slots.get(i).end() > nextStart) {
                WeeklySlot slot = slots.get(i);
                throw new InvalidDataException("OVERLAPPING_HOURS",
                        "The slot of " + slot.day() + " at " + slot.from() + " overlaps the next one");
            }
        }
    }
}
