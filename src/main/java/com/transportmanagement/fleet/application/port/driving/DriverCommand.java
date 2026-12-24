package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.Licence;
import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.WeeklyHours;
import java.util.List;

/** @param version the one that was read; only updates need it */
public record DriverCommand(
        Code code,
        String name,
        long basePointId,
        List<Licence> licences,
        List<Long> vehicleIds,
        WeeklyHours shifts,
        boolean active,
        Long version) {

    public Driver toDriver(Long id, Long version) {
        return new Driver(id, version, code, name, basePointId, licences, vehicleIds, shifts, active);
    }
}
