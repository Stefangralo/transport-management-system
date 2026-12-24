package com.transportmanagement.fleet.application.port.driven;

import com.transportmanagement.fleet.domain.VehicleDowntime;
import java.util.List;

public interface DowntimeRepository {

    /** Sorted by date. */
    List<VehicleDowntime> findByVehicle(long vehicleId);

    /** Inserts when the id is null; otherwise updates. */
    VehicleDowntime save(VehicleDowntime downtime);

    void delete(long id);

    void deleteByVehicle(long vehicleId);
}
