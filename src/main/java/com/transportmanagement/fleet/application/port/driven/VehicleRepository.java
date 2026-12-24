package com.transportmanagement.fleet.application.port.driven;

import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface VehicleRepository {

    /** Sorted by plate. Null filters match everything. */
    PageResult<Vehicle> find(String plate, VehicleType type, Long basePointId, Boolean active, PageQuery page);

    Optional<Vehicle> findById(long id);

    /** Nobody else can change it, or give it to a driver, until the transaction ends. */
    Optional<Vehicle> findByIdToChange(long id);

    /** Same as findByIdToChange, for many at once. */
    List<Vehicle> findByPlatesToChange(Collection<Plate> plates);

    /** Nobody can change them until the transaction ends, but others can read them this way too. */
    List<Vehicle> findByIdsUnchanged(Collection<Long> ids);

    Map<Plate, Long> idsByPlate();

    boolean existsByPlate(Plate plate);

    /** Inserts when the id is null; otherwise updates. */
    Vehicle save(Vehicle vehicle);

    /** Same as save, for many at once. */
    void saveAll(List<Vehicle> vehicles);

    void delete(long id);
}
