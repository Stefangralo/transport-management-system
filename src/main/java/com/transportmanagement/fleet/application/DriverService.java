package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.AbsenceRepository;
import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.application.port.driving.DriverCommand;
import com.transportmanagement.fleet.application.port.driving.ManageDriversUseCase;
import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class DriverService implements ManageDriversUseCase {

    private final DriverRepository drivers;
    private final VehicleRepository vehicles;
    private final AbsenceRepository absences;
    private final FindPointsUseCase points;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Driver> list(
            String text, Long vehicleId, Long basePointId, Boolean active, PageQuery page) {
        return drivers.find(text, vehicleId, basePointId, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public Driver get(long id) {
        return drivers.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public Driver create(DriverCommand command) {
        requireFreeCode(command);
        return drivers.save(checked(command.toDriver(null, null)));
    }

    @Override
    public Driver update(long id, DriverCommand command) {
        Driver current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        if (!current.code().equals(command.code())) {
            requireFreeCode(command);
        }
        Driver updated = checked(command.toDriver(id, current.version()));
        return updated.equals(current) ? current : drivers.save(updated);
    }

    @Override
    public void delete(long id) {
        drivers.findByIdToChange(id).orElseThrow(() -> notFound(id));
        absences.deleteByDriver(id);
        drivers.delete(id);
    }

    private Driver checked(Driver driver) {
        FleetRules.requireBase(driver.basePointId(), points.findByIds(List.of(driver.basePointId())).keySet());
        FleetRules.requireLicences(driver, vehicles.findByIdsUnchanged(driver.vehicleIds()).stream()
                .collect(Collectors.toMap(Vehicle::id, Function.identity())));
        return driver;
    }

    private void requireFreeCode(DriverCommand command) {
        if (drivers.existsByCode(command.code())) {
            throw new ConflictException("DUPLICATE_CODE", "There is already a driver with code " + command.code());
        }
    }

    private static NotFoundException notFound(long id) {
        return new NotFoundException("Driver", id);
    }
}
