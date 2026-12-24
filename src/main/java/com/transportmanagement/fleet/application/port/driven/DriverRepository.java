package com.transportmanagement.fleet.application.port.driven;

import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DriverRepository {

    /** Sorted by code. Null filters match everything. */
    PageResult<Driver> find(String text, Long vehicleId, Long basePointId, Boolean active, PageQuery page);

    Optional<Driver> findById(long id);

    /** Nobody else can change the driver this way until the transaction ends. */
    Optional<Driver> findByIdToChange(long id);

    List<Driver> findByCodes(Collection<Code> codes);

    /** The drivers who may drive at least one of the vehicles. */
    List<Driver> findByVehicleIds(Collection<Long> vehicleIds);

    boolean existsByCode(Code code);

    /** Inserts when the id is null; otherwise updates. */
    Driver save(Driver driver);

    /** Same as save, for many at once. */
    void saveAll(List<Driver> drivers);

    void delete(long id);
}
