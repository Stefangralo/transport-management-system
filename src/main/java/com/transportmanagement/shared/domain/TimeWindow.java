package com.transportmanagement.shared.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** From one moment to another, the second one not included. Kept in whole seconds. */
public record TimeWindow(Instant from, Instant to) {

    public TimeWindow {
        from = from.truncatedTo(ChronoUnit.SECONDS);
        to = to.truncatedTo(ChronoUnit.SECONDS);
        if (!from.isBefore(to)) {
            throw new InvalidDataException("INVALID_WINDOW", "The end must be after the start");
        }
    }

    public boolean overlaps(TimeWindow other) {
        return from.isBefore(other.to) && other.from.isBefore(to);
    }
}
