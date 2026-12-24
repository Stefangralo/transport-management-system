package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;

public interface ManageDriversUseCase {

    /** @param vehicleId only the drivers who may drive it */
    PageResult<Driver> list(String text, Long vehicleId, Long basePointId, Boolean active, PageQuery page);

    Driver get(long id);

    Driver create(DriverCommand command);

    Driver update(long id, DriverCommand command);

    /** Removes the absences too. */
    void delete(long id);
}
