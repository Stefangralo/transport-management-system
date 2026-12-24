package com.transportmanagement.point.adapter.driving.web;

import com.transportmanagement.api.model.AccessDto;
import com.transportmanagement.api.model.AddressDto;
import com.transportmanagement.api.model.CoordinatesDto;
import com.transportmanagement.api.model.OperationalPointInputDto;
import com.transportmanagement.api.model.PointTypeDto;
import com.transportmanagement.point.application.port.driving.PointCommand;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvCells;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvReader;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvRow;
import com.transportmanagement.shared.application.imports.ImportRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PointCsvReader {

    private static final List<String> COLUMNS = List.of(
            "code", "name", "type", "street", "postalCode", "city", "country", "latitude", "longitude", "timezone",
            "openingHours", "loadingDock", "maxLengthMm", "maxHeightMm", "maxGrossWeightKg", "active");

    private final CsvReader csv;
    private final PointWebMapper mapper;

    List<ImportRow<PointCommand>> read(Resource file) {
        return csv.read(file, COLUMNS, PointCsvReader::toInput, (row, input) -> mapper.toCommand(input));
    }

    private static OperationalPointInputDto toInput(CsvRow row) {
        return new OperationalPointInputDto()
                .code(row.text("code"))
                .name(row.text("name"))
                .type(row.parse("type", PointTypeDto::fromValue, "is not a type of operational point"))
                .address(new AddressDto()
                        .street(row.text("street"))
                        .postalCode(row.text("postalCode"))
                        .city(row.text("city"))
                        .country(row.text("country")))
                .coordinates(new CoordinatesDto()
                        .latitude(row.decimal("latitude"))
                        .longitude(row.decimal("longitude")))
                .timezone(row.text("timezone"))
                .openingHours(row.parseList("openingHours", CsvCells::weeklyHours, CsvCells.HOURS_HELP))
                .access(new AccessDto()
                        .loadingDock(row.bool("loadingDock"))
                        .maxLengthMm(row.integer("maxLengthMm"))
                        .maxHeightMm(row.integer("maxHeightMm"))
                        .maxGrossWeightKg(row.integer("maxGrossWeightKg")))
                .active(row.bool("active"));
    }
}
