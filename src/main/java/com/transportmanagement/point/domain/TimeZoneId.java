package com.transportmanagement.point.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import java.time.ZoneId;

/** IANA time zone, such as Europe/Madrid. Fixed offsets are not accepted: they ignore daylight saving. */
public record TimeZoneId(String value) {

    public TimeZoneId {
        if (!ZoneId.getAvailableZoneIds().contains(value)) {
            throw new InvalidDataException("UNKNOWN_TIMEZONE", "Unknown time zone " + value);
        }
    }

    public ZoneId toZoneId() {
        return ZoneId.of(value);
    }
}
