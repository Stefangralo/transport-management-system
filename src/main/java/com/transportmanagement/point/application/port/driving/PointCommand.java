package com.transportmanagement.point.application.port.driving;

import com.transportmanagement.point.domain.Access;
import com.transportmanagement.point.domain.Address;
import com.transportmanagement.point.domain.Coordinates;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.point.domain.TimeZoneId;
import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.WeeklyHours;

/** @param version the one that was read; only updates need it */
public record PointCommand(
        Code code,
        String name,
        PointType type,
        Address address,
        Coordinates coordinates,
        TimeZoneId timezone,
        WeeklyHours openingHours,
        Access access,
        boolean active,
        Long version) {

    public OperationalPoint toPoint(Long id, Long version) {
        return new OperationalPoint(
                id, version, code, name, type, address, coordinates, timezone, openingHours, access, active);
    }
}
