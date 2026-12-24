package com.transportmanagement.point.application.port.driving;

import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportPointsUseCase {

    /** Creates or updates by code. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<PointCommand>> rows, boolean dryRun);
}
