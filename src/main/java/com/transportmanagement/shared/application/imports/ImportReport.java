package com.transportmanagement.shared.application.imports;

import java.util.List;

/** With errors nothing is saved, and the counts say what the correct rows would have done. */
public record ImportReport(boolean applied, int created, int updated, int unchanged, List<RowError> errors) {
}
