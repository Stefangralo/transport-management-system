package com.transportmanagement.point.application;

import com.transportmanagement.point.application.port.driven.PointRepository;
import com.transportmanagement.point.application.port.driving.ImportPointsUseCase;
import com.transportmanagement.point.application.port.driving.PointCommand;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.shared.application.imports.ImportPlan;
import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class PointImportService implements ImportPointsUseCase {

    private final PointRepository points;

    @Override
    public ImportReport importAll(List<ImportRow<PointCommand>> rows, boolean dryRun) {
        Map<Code, OperationalPoint> stored = points.findByCodes(ImportRow.collect(rows, PointCommand::code)).stream()
                .collect(Collectors.toMap(OperationalPoint::code, Function.identity()));
        return ImportPlan.of(rows, PointCommand::code, stored, PointImportService::build)
                .run(dryRun, points::saveAll);
    }

    private static OperationalPoint build(PointCommand command, OperationalPoint stored) {
        return stored == null
                ? command.toPoint(null, null)
                : command.toPoint(stored.id(), stored.version());
    }
}
