package com.transportmanagement.fleet.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import com.transportmanagement.shared.domain.Temperature;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/**
 * @param grossWeightKg maximum authorised mass, load included
 * @param payloadKg     heaviest load
 * @param palletSpaces  pallets that fit on the floor
 * @param temperatures  the ones it can keep, one at a time
 * @param basePointId   operational point where it is parked
 */
public record Vehicle(
        Long id,
        Long version,
        Plate plate,
        VehicleType type,
        int grossWeightKg,
        int payloadKg,
        int palletSpaces,
        Dimensions dimensions,
        Set<Temperature> temperatures,
        boolean tailLift,
        long basePointId,
        boolean active) {

    private static final int MAX_WEIGHT_B = 3_500;
    private static final int MAX_WEIGHT_C1 = 7_500;

    public Vehicle {
        temperatures = Collections.unmodifiableSet(new TreeSet<>(temperatures));
        if (payloadKg < 1 || payloadKg >= grossWeightKg) {
            throw new InvalidDataException("INVALID_PAYLOAD",
                    "The payload must be positive and lower than the gross weight");
        }
        if (palletSpaces < 1) {
            throw new InvalidDataException("INVALID_PALLET_SPACES", "A vehicle needs room for a pallet");
        }
        if (temperatures.isEmpty()) {
            throw new InvalidDataException("INVALID_TEMPERATURES", "A vehicle keeps at least one temperature");
        }
    }

    public LicenceCategory requiredLicence() {
        if (type == VehicleType.ARTICULATED) {
            return LicenceCategory.CE;
        }
        if (grossWeightKg <= MAX_WEIGHT_B) {
            return LicenceCategory.B;
        }
        return grossWeightKg <= MAX_WEIGHT_C1 ? LicenceCategory.C1 : LicenceCategory.C;
    }
}
