package com.transportmanagement.point.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import java.util.stream.Stream;

/**
 * What a vehicle finds when it arrives.
 *
 * @param loadingDock      without one, pallets need a tail lift
 * @param maxLengthMm      longest vehicle that can get in; null without limit, like the other two
 * @param maxHeightMm      tallest vehicle
 * @param maxGrossWeightKg heaviest vehicle, by its maximum authorised mass
 */
public record Access(boolean loadingDock, Integer maxLengthMm, Integer maxHeightMm, Integer maxGrossWeightKg) {

    public Access {
        if (Stream.of(maxLengthMm, maxHeightMm, maxGrossWeightKg).anyMatch(limit -> limit != null && limit < 1)) {
            throw new InvalidDataException("INVALID_ACCESS", "Every limit must be positive");
        }
    }
}
