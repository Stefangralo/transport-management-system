package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.shared.domain.InvalidDataException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.experimental.UtilityClass;

/** Checks that involve several records. The data comes loaded, so that imports do not query row by row. */
@UtilityClass
class FleetRules {

    void requireBase(long pointId, Set<Long> points) {
        if (!points.contains(pointId)) {
            throw new InvalidDataException("UNKNOWN_POINT", "Operational point " + pointId + " does not exist");
        }
    }

    void requireLicences(Driver driver, Map<Long, Vehicle> vehicles) {
        for (long id : driver.vehicleIds()) {
            Vehicle vehicle = vehicles.get(id);
            if (vehicle == null) {
                throw new InvalidDataException("UNKNOWN_VEHICLE", "Vehicle " + id + " does not exist");
            }
            driver.requireLicenceFor(vehicle);
        }
    }

    void requireLicences(Vehicle vehicle, List<Driver> drivers) {
        drivers.forEach(driver -> driver.requireLicenceFor(vehicle));
    }
}
