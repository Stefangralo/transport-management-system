package com.transportmanagement.fleet.domain;

import com.transportmanagement.shared.domain.TimeWindow;

/** Time that a vehicle cannot be used, such as a visit to the workshop. */
public record VehicleDowntime(Long id, Long version, long vehicleId, DowntimeReason reason, TimeWindow window) {
}
