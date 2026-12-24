package com.transportmanagement.fleet.domain;

import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.InvalidDataException;
import com.transportmanagement.shared.domain.WeeklyHours;
import java.util.Comparator;
import java.util.List;

/**
 * @param code        employee number
 * @param basePointId operational point where the driver starts and ends
 * @param licences    at most one of each category
 * @param vehicleIds  the vehicles this driver may drive
 * @param shifts      usual working hours, in the time zone of the base
 */
public record Driver(
        Long id,
        Long version,
        Code code,
        String name,
        long basePointId,
        List<Licence> licences,
        List<Long> vehicleIds,
        WeeklyHours shifts,
        boolean active) {

    public Driver {
        licences = licences.stream().sorted(Comparator.comparing(Licence::category)).toList();
        vehicleIds = vehicleIds.stream().distinct().sorted().toList();
        if (licences.stream().map(Licence::category).distinct().count() < licences.size()) {
            throw new InvalidDataException("DUPLICATE_LICENCE", "A licence category appears twice");
        }
    }

    /**
     * Expiry dates do not count here: a licence that expires is renewed, and the permission to drive the vehicle
     * stays. What matters on a given day is a question for whoever plans that day.
     */
    public void requireLicenceFor(Vehicle vehicle) {
        if (licences.stream().noneMatch(licence -> licence.category().covers(vehicle.requiredLicence()))) {
            throw new ConflictException("MISSING_LICENCE", "Driver " + code + " may drive " + vehicle.plate()
                    + " only with a licence " + vehicle.requiredLicence());
        }
    }
}
