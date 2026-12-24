package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.application.port.driving.ImportVehiclesUseCase;
import com.transportmanagement.fleet.application.port.driving.VehicleCommand;
import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.application.imports.ImportPlan;
import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class VehicleImportService implements ImportVehiclesUseCase {

    private final VehicleRepository vehicles;
    private final DriverRepository drivers;
    private final FindPointsUseCase points;

    @Override
    public ImportReport importAll(List<ImportRow<VehicleCommand>> rows, boolean dryRun) {
        Map<Plate, Vehicle> stored = vehicles
                .findByPlatesToChange(ImportRow.collect(rows, VehicleCommand::plate)).stream()
                .collect(Collectors.toMap(Vehicle::plate, Function.identity()));
        Set<Long> bases = points.findByIds(ImportRow.collect(rows, VehicleCommand::basePointId)).keySet();
        Map<Long, List<Driver>> driversByVehicle = driversOf(stored.values().stream().map(Vehicle::id).toList());
        return ImportPlan.of(rows, VehicleCommand::plate, stored, (command, before) -> {
            FleetRules.requireBase(command.basePointId(), bases);
            if (before == null) {
                return command.toVehicle(null, null);
            }
            Vehicle vehicle = command.toVehicle(before.id(), before.version());
            FleetRules.requireLicences(vehicle, driversByVehicle.getOrDefault(before.id(), List.of()));
            return vehicle;
        }).run(dryRun, vehicles::saveAll);
    }

    private Map<Long, List<Driver>> driversOf(List<Long> vehicleIds) {
        Map<Long, List<Driver>> byVehicle = new HashMap<>();
        for (Driver driver : drivers.findByVehicleIds(vehicleIds)) {
            for (Long vehicleId : driver.vehicleIds()) {
                byVehicle.computeIfAbsent(vehicleId, id -> new ArrayList<>()).add(driver);
            }
        }
        return byVehicle;
    }
}
