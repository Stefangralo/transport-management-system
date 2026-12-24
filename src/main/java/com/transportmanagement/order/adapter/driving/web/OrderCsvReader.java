package com.transportmanagement.order.adapter.driving.web;

import com.transportmanagement.api.model.LoadDto;
import com.transportmanagement.api.model.StopDto;
import com.transportmanagement.api.model.TemperatureDto;
import com.transportmanagement.api.model.TimeWindowDto;
import com.transportmanagement.api.model.TransportOrderInputDto;
import com.transportmanagement.order.application.port.driving.OrderCommand;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvReader;
import com.transportmanagement.shared.adapter.driving.web.csv.CsvRow;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class OrderCsvReader {

    private static final List<String> COLUMNS = List.of(
            "reference", "pickup", "pickupFrom", "pickupTo", "delivery", "deliveryFrom", "deliveryTo",
            "pallets", "weightKg", "temperature", "notes");

    private final CsvReader csv;
    private final OrderWebMapper mapper;
    private final FindPointsUseCase points;

    List<ImportRow<OrderCommand>> read(Resource file) {
        Map<Code, Long> ids = points.idsByCode();
        return csv.read(file, COLUMNS, row -> toInput(row, ids), (row, input) -> mapper.toCommand(input));
    }

    private static TransportOrderInputDto toInput(CsvRow row, Map<Code, Long> ids) {
        return new TransportOrderInputDto()
                .reference(row.text("reference"))
                .pickup(stop(row, "pickup", ids))
                .delivery(stop(row, "delivery", ids))
                .load(new LoadDto()
                        .pallets(row.integer("pallets"))
                        .weightKg(row.integer("weightKg"))
                        .temperature(row.parse("temperature", TemperatureDto::fromValue, "is not a temperature")))
                .notes(row.text("notes"));
    }

    private static StopDto stop(CsvRow row, String column, Map<Code, Long> ids) {
        return new StopDto()
                .pointId(row.reference(column, Code::new, ids, "is not the code of an operational point"))
                .window(new TimeWindowDto()
                        .from(time(row, column + "From"))
                        .to(time(row, column + "To")));
    }

    private static OffsetDateTime time(CsvRow row, String column) {
        return row.require(column, OffsetDateTime::parse, "must look like 2030-01-31T08:00:00+01:00");
    }
}
