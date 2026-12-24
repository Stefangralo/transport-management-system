package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.DowntimeReason;
import com.transportmanagement.fleet.domain.VehicleDowntime;
import com.transportmanagement.shared.domain.TimeWindow;

/** @param version the one that was read; only updates need it */
public record DowntimeCommand(DowntimeReason reason, TimeWindow window, Long version) {

    public VehicleDowntime toDowntime(Long id, Long version, long vehicleId) {
        return new VehicleDowntime(id, version, vehicleId, reason, window);
    }
}
