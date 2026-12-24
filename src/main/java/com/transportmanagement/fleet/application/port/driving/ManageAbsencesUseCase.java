package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.fleet.domain.DriverAbsence;
import java.util.List;

/** The absences of a driver never overlap. */
public interface ManageAbsencesUseCase {

    List<DriverAbsence> list(long driverId);

    DriverAbsence create(long driverId, AbsenceCommand command);

    DriverAbsence update(long driverId, long id, AbsenceCommand command);

    void delete(long driverId, long id);
}
