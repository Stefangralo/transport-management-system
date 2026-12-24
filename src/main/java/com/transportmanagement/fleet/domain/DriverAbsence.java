package com.transportmanagement.fleet.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import java.time.LocalDate;

/** Whole days that a driver does not work, both ends included. */
public record DriverAbsence(
        Long id, Long version, long driverId, AbsenceReason reason, LocalDate from, LocalDate to) {

    public DriverAbsence {
        if (to.isBefore(from)) {
            throw new InvalidDataException("INVALID_DATES", "The last day cannot be before the first one");
        }
    }

    public boolean overlaps(DriverAbsence other) {
        return !from.isAfter(other.to) && !other.from.isAfter(to);
    }
}
