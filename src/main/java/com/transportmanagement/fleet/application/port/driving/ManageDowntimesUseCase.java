package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.VehicleDowntime;
import java.util.List;

/** The downtimes of a vehicle never overlap. */
public interface ManageDowntimesUseCase {

    List<VehicleDowntime> list(long vehicleId);

    VehicleDowntime create(long vehicleId, DowntimeCommand command);

    VehicleDowntime update(long vehicleId, long id, DowntimeCommand command);

    void delete(long vehicleId, long id);
}
