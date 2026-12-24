package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.Dimensions;
import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.shared.domain.Temperature;
import java.util.Set;

/** @param version the one that was read; only updates need it */
public record VehicleCommand(
        Plate plate,
        VehicleType type,
        int grossWeightKg,
        int payloadKg,
        int palletSpaces,
        Dimensions dimensions,
        Set<Temperature> temperatures,
        boolean tailLift,
        long basePointId,
        boolean active,
        Long version) {

    public Vehicle toVehicle(Long id, Long version) {
        return new Vehicle(id, version, plate, type, grossWeightKg, payloadKg, palletSpaces, dimensions,
                temperatures, tailLift, basePointId, active);
    }
}
