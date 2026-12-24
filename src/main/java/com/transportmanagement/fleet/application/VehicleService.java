package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.DowntimeRepository;
import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.application.port.driving.ManageVehiclesUseCase;
import com.transportmanagement.fleet.application.port.driving.VehicleCommand;
import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class VehicleService implements ManageVehiclesUseCase {

    private final VehicleRepository vehicles;
    private final DriverRepository drivers;
    private final DowntimeRepository downtimes;
    private final FindPointsUseCase points;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Vehicle> list(
            String plate, VehicleType type, Long basePointId, Boolean active, PageQuery page) {
        return vehicles.find(plate, type, basePointId, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Plate, Long> idsByPlate() {
        return vehicles.idsByPlate();
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicle get(long id) {
        return vehicles.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public Vehicle create(VehicleCommand command) {
        requireFreePlate(command);
        requireBase(command);
        return vehicles.save(command.toVehicle(null, null));
    }

    @Override
    public Vehicle update(long id, VehicleCommand command) {
        Vehicle current = vehicles.findByIdToChange(id).orElseThrow(() -> notFound(id));
        Versions.requireCurrent(command.version(), current.version());
        if (!current.plate().equals(command.plate())) {
            requireFreePlate(command);
        }
        requireBase(command);
        Vehicle updated = command.toVehicle(id, current.version());
        FleetRules.requireLicences(updated, drivers.findByVehicleIds(List.of(id)));
        return updated.equals(current) ? current : vehicles.save(updated);
    }

    @Override
    public void delete(long id) {
        vehicles.findByIdToChange(id).orElseThrow(() -> notFound(id));
        downtimes.deleteByVehicle(id);
        vehicles.delete(id);
    }

    private void requireBase(VehicleCommand command) {
        FleetRules.requireBase(command.basePointId(), points.findByIds(List.of(command.basePointId())).keySet());
    }

    private void requireFreePlate(VehicleCommand command) {
        if (vehicles.existsByPlate(command.plate())) {
            throw new ConflictException("DUPLICATE_PLATE",
                    "There is already a vehicle with plate " + command.plate());
        }
    }

    private static NotFoundException notFound(long id) {
        return new NotFoundException("Vehicle", id);
    }
}
