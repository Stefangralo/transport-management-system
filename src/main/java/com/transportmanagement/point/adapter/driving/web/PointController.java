package com.transportmanagement.point.adapter.driving.web;

import com.transportmanagement.api.OperationalPointsApi;
import com.transportmanagement.api.model.ImportReportDto;
import com.transportmanagement.api.model.OperationalPointDto;
import com.transportmanagement.api.model.OperationalPointInputDto;
import com.transportmanagement.api.model.OperationalPointPageDto;
import com.transportmanagement.api.model.PointTypeDto;
import com.transportmanagement.point.application.port.driving.ImportPointsUseCase;
import com.transportmanagement.point.application.port.driving.ManagePointsUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.ImportReportMapper;
import com.transportmanagement.shared.application.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class PointController implements OperationalPointsApi {

    private final ManagePointsUseCase points;
    private final ImportPointsUseCase imports;
    private final PointWebMapper mapper;
    private final PointCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<OperationalPointPageDto> listPoints(
            String q, PointTypeDto type, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toDto(
                points.list(q, mapper.toDomain(type), active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<OperationalPointDto> getPoint(Long id) {
        return ResponseEntity.ok(mapper.toDto(points.get(id)));
    }

    @Override
    public ResponseEntity<OperationalPointDto> createPoint(OperationalPointInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(points.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<OperationalPointDto> updatePoint(Long id, OperationalPointInputDto input) {
        return ResponseEntity.ok(mapper.toDto(points.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deletePoint(Long id) {
        points.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importPoints(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
