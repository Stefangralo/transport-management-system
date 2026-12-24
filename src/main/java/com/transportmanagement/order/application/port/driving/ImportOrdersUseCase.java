package com.transportmanagement.order.application.port.driving;

import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportOrdersUseCase {

    /** Creates or updates by reference. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<OrderCommand>> rows, boolean dryRun);
}
