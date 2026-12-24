package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import java.util.Map;

public interface ManageVehiclesUseCase {

    PageResult<Vehicle> list(String plate, VehicleType type, Long basePointId, Boolean active, PageQuery page);

    Map<Plate, Long> idsByPlate();

    Vehicle get(long id);

    Vehicle create(VehicleCommand command);

    /** The drivers who may drive it must still have the right licence. */
    Vehicle update(long id, VehicleCommand command);

    /** Removes its downtimes too. */
    void delete(long id);
}
