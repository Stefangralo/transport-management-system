package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.VehicleDowntimesApi;
import com.transportmanagement.api.model.VehicleDowntimeDto;
import com.transportmanagement.api.model.VehicleDowntimeInputDto;
import com.transportmanagement.fleet.application.port.driving.ManageDowntimesUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class DowntimeController implements VehicleDowntimesApi {

    private final ManageDowntimesUseCase downtimes;
    private final FleetWebMapper mapper;

    @Override
    public ResponseEntity<List<VehicleDowntimeDto>> listVehicleDowntimes(Long vehicleId) {
        return ResponseEntity.ok(mapper.toDowntimes(downtimes.list(vehicleId)));
    }

    @Override
    public ResponseEntity<VehicleDowntimeDto> createVehicleDowntime(
            Long vehicleId, VehicleDowntimeInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(downtimes.create(vehicleId, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<VehicleDowntimeDto> updateVehicleDowntime(
            Long vehicleId, Long id, VehicleDowntimeInputDto input) {
        return ResponseEntity.ok(mapper.toDto(downtimes.update(vehicleId, id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteVehicleDowntime(Long vehicleId, Long id) {
        downtimes.delete(vehicleId, id);
        return ResponseEntity.noContent().build();
    }
}
