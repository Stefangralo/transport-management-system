package com.transportmanagement.fleet.application.port.driven;

import com.transportmanagement.fleet.domain.DriverAbsence;
import java.util.List;

public interface AbsenceRepository {

    /** Sorted by date. */
    List<DriverAbsence> findByDriver(long driverId);

    /** Inserts when the id is null; otherwise updates. */
    DriverAbsence save(DriverAbsence absence);

    void delete(long id);

    void deleteByDriver(long driverId);
}
