package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.model.DriverInputDto;
import com.transportmanagement.api.model.LicenceCategoryDto;
import com.transportmanagement.api.model.LicenceDto;
import com.transportmanagement.fleet.application.port.driving.DriverCommand;
import com.transportmanagement.fleet.application.port.driving.ManageVehiclesUseCase;
import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvCells;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvReader;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvRow;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class DriverCsvReader {

    private static final List<String> COLUMNS =
            List.of("code", "name", "base", "licences", "vehicles", "shifts", "active");

    private final CsvReader csv;
    private final FleetWebMapper mapper;
    private final FindPointsUseCase points;
    private final ManageVehiclesUseCase vehicles;

    List<ImportRow<DriverCommand>> read(Resource file) {
        Map<Code, Long> bases = points.idsByCode();
        Map<Plate, Long> plates = vehicles.idsByPlate();
        return csv.read(file, COLUMNS, row -> toInput(row, bases, plates), (row, input) -> mapper.toCommand(input));
    }

    private static DriverInputDto toInput(CsvRow row, Map<Code, Long> bases, Map<Plate, Long> plates) {
        return new DriverInputDto()
                .code(row.text("code"))
                .name(row.text("name"))
                .basePointId(row.reference("base", Code::new, bases, "is not the code of an operational point"))
                .licences(row.parseList("licences", cell -> CsvCells.list(cell, DriverCsvReader::licence),
                        "must look like B:2030-12-31|CE:2028-06-30"))
                .vehicleIds(row.parseList("vehicles",
                        cell -> CsvCells.list(cell, plate -> CsvCells.known(plates, new Plate(plate))),
                        "must be plates of existing vehicles, separated by |"))
                .shifts(row.parseList("shifts", CsvCells::weeklyHours, CsvCells.HOURS_HELP))
                .active(row.bool("active"));
    }

    private static LicenceDto licence(String text) {
        String[] parts = text.split(":", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException(text);
        }
        return new LicenceDto(LicenceCategoryDto.fromValue(parts[0].trim()), LocalDate.parse(parts[1].trim()));
    }
}
