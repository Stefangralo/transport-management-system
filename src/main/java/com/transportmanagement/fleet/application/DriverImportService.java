package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.application.port.driving.DriverCommand;
import com.transportmanagement.fleet.application.port.driving.ImportDriversUseCase;
import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.application.imports.ImportPlan;
import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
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
class DriverImportService implements ImportDriversUseCase {

    private final DriverRepository drivers;
    private final VehicleRepository vehicles;
    private final FindPointsUseCase points;

    @Override
    public ImportReport importAll(List<ImportRow<DriverCommand>> rows, boolean dryRun) {
        Map<Code, Driver> stored = drivers.findByCodes(ImportRow.collect(rows, DriverCommand::code)).stream()
                .collect(Collectors.toMap(Driver::code, Function.identity()));
        Set<Long> bases = points.findByIds(ImportRow.collect(rows, DriverCommand::basePointId)).keySet();
        Set<Long> vehicleIds = ImportRow.collect(rows, DriverCommand::vehicleIds).stream()
                .flatMap(List::stream)
                .collect(Collectors.toSet());
        Map<Long, Vehicle> allowed = vehicles.findByIdsUnchanged(vehicleIds).stream()
                .collect(Collectors.toMap(Vehicle::id, Function.identity()));
        return ImportPlan.of(rows, DriverCommand::code, stored, (command, before) -> {
            FleetRules.requireBase(command.basePointId(), bases);
            Driver driver = before == null
                    ? command.toDriver(null, null)
                    : command.toDriver(before.id(), before.version());
            FleetRules.requireLicences(driver, allowed);
            return driver;
        }).run(dryRun, drivers::saveAll);
    }
}
