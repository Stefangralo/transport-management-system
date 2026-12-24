package com.transportmanagement.point.domain;

import com.transportmanagement.shared.domain.InvalidDataException;

/** WGS 84 degrees, as in GPS. */
public record Coordinates(double latitude, double longitude) {

    public Coordinates {
        if (!(Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180)) {
            throw new InvalidDataException("INVALID_COORDINATES",
                    "The latitude goes from -90 to 90 and the longitude from -180 to 180");
        }
    }
}
