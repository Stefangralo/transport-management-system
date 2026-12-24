package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.AbsenceReason;
import com.transportmanagement.fleet.domain.DriverAbsence;
import java.time.LocalDate;

/** @param version the one that was read; only updates need it */
public record AbsenceCommand(AbsenceReason reason, LocalDate from, LocalDate to, Long version) {

    public DriverAbsence toAbsence(Long id, Long version, long driverId) {
        return new DriverAbsence(id, version, driverId, reason, from, to);
    }
}
