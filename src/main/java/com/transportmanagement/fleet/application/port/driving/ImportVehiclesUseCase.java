package com.transportmanagement.fleet.application.port.driving;

import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportVehiclesUseCase {

    /** Creates or updates by plate. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<VehicleCommand>> rows, boolean dryRun);
}
