package com.transportmanagement.point.domain;

import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.WeeklyHours;

/**
 * A place where vehicles load, unload or are based.
 *
 * @param openingHours when it serves vehicles, in its own time zone
 */
public record OperationalPoint(
        Long id,
        Long version,
        Code code,
        String name,
        PointType type,
        Address address,
        Coordinates coordinates,
        TimeZoneId timezone,
        WeeklyHours openingHours,
        Access access,
        boolean active) {
}
