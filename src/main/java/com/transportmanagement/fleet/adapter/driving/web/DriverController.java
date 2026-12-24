package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.DriversApi;
import com.transportmanagement.api.model.ImportReportDto;
import com.transportmanagement.api.model.DriverDto;
import com.transportmanagement.api.model.DriverInputDto;
import com.transportmanagement.api.model.DriverPageDto;
import com.transportmanagement.fleet.application.port.driving.ImportDriversUseCase;
import com.transportmanagement.fleet.application.port.driving.ManageDriversUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.ImportReportMapper;
import com.transportmanagement.shared.application.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class DriverController implements DriversApi {

    private final ManageDriversUseCase drivers;
    private final ImportDriversUseCase imports;
    private final FleetWebMapper mapper;
    private final DriverCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<DriverPageDto> listDrivers(
            String q, Long vehicleId, Long basePointId, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toDriverPage(
                drivers.list(q, vehicleId, basePointId, active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<DriverDto> getDriver(Long id) {
        return ResponseEntity.ok(mapper.toDto(drivers.get(id)));
    }

    @Override
    public ResponseEntity<DriverDto> createDriver(DriverInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(drivers.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<DriverDto> updateDriver(Long id, DriverInputDto input) {
        return ResponseEntity.ok(mapper.toDto(drivers.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteDriver(Long id) {
        drivers.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importDrivers(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
