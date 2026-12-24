package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.model.TemperatureDto;
import com.transportmanagement.api.model.VehicleDimensionsDto;
import com.transportmanagement.api.model.VehicleInputDto;
import com.transportmanagement.api.model.VehicleTypeDto;
import com.transportmanagement.fleet.application.port.driving.VehicleCommand;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvCells;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvReader;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvRow;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class VehicleCsvReader {

    private static final List<String> COLUMNS = List.of(
            "plate", "type", "grossWeightKg", "payloadKg", "palletSpaces", "lengthMm", "widthMm", "heightMm",
            "temperatures", "tailLift", "base", "active");

    private final CsvReader csv;
    private final FleetWebMapper mapper;
    private final FindPointsUseCase points;

    List<ImportRow<VehicleCommand>> read(Resource file) {
        Map<Code, Long> bases = points.idsByCode();
        return csv.read(file, COLUMNS, row -> toInput(row, bases), (row, input) -> mapper.toCommand(input));
    }

    private static VehicleInputDto toInput(CsvRow row, Map<Code, Long> bases) {
        return new VehicleInputDto()
                .plate(row.text("plate"))
                .type(row.parse("type", VehicleTypeDto::fromValue, "is not a type of vehicle"))
                .grossWeightKg(row.integer("grossWeightKg"))
                .payloadKg(row.integer("payloadKg"))
                .palletSpaces(row.integer("palletSpaces"))
                .dimensions(new VehicleDimensionsDto()
                        .lengthMm(row.integer("lengthMm"))
                        .widthMm(row.integer("widthMm"))
                        .heightMm(row.integer("heightMm")))
                .temperatures(row.parseList("temperatures",
                        cell -> CsvCells.list(cell, TemperatureDto::fromValue), "must look like AMBIENT|CHILLED"))
                .tailLift(row.bool("tailLift"))
                .basePointId(row.reference("base", Code::new, bases, "is not the code of an operational point"))
                .active(row.bool("active"));
    }
}
