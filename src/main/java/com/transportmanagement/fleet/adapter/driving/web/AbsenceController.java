package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.DriverAbsencesApi;
import com.transportmanagement.api.model.DriverAbsenceDto;
import com.transportmanagement.api.model.DriverAbsenceInputDto;
import com.transportmanagement.fleet.application.port.driving.ManageAbsencesUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class AbsenceController implements DriverAbsencesApi {

    private final ManageAbsencesUseCase absences;
    private final FleetWebMapper mapper;

    @Override
    public ResponseEntity<List<DriverAbsenceDto>> listDriverAbsences(Long driverId) {
        return ResponseEntity.ok(mapper.toAbsences(absences.list(driverId)));
    }

    @Override
    public ResponseEntity<DriverAbsenceDto> createDriverAbsence(Long driverId, DriverAbsenceInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(absences.create(driverId, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<DriverAbsenceDto> updateDriverAbsence(Long driverId, Long id, DriverAbsenceInputDto input) {
        return ResponseEntity.ok(mapper.toDto(absences.update(driverId, id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteDriverAbsence(Long driverId, Long id) {
        absences.delete(driverId, id);
        return ResponseEntity.noContent().build();
    }
}
