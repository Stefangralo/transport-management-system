package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.VehiclesApi;
import com.transportmanagement.api.model.ImportReportDto;
import com.transportmanagement.api.model.VehicleDto;
import com.transportmanagement.api.model.VehicleInputDto;
import com.transportmanagement.api.model.VehiclePageDto;
import com.transportmanagement.api.model.VehicleTypeDto;
import com.transportmanagement.fleet.application.port.driving.ImportVehiclesUseCase;
import com.transportmanagement.fleet.application.port.driving.ManageVehiclesUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.ImportReportMapper;
import com.transportmanagement.shared.application.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class VehicleController implements VehiclesApi {

    private final ManageVehiclesUseCase vehicles;
    private final ImportVehiclesUseCase imports;
    private final FleetWebMapper mapper;
    private final VehicleCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<VehiclePageDto> listVehicles(
            String q, VehicleTypeDto type, Long basePointId, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toVehiclePage(
                vehicles.list(q, mapper.toDomain(type), basePointId, active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<VehicleDto> getVehicle(Long id) {
        return ResponseEntity.ok(mapper.toDto(vehicles.get(id)));
    }

    @Override
    public ResponseEntity<VehicleDto> createVehicle(VehicleInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(vehicles.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<VehicleDto> updateVehicle(Long id, VehicleInputDto input) {
        return ResponseEntity.ok(mapper.toDto(vehicles.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteVehicle(Long id) {
        vehicles.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importVehicles(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
