package com.transportmanagement.shared.application.imports;

import com.transportmanagement.shared.domain.InvalidDataException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/** Compares the rows of a file with the stored records, without saving anything. */
public record ImportPlan<T>(List<T> changes, int created, int updated, int unchanged, List<RowError> errors) {

    /**
     * @param key    what identifies a record; a file cannot repeat it
     * @param stored current records by key
     * @param build  makes the record from the row and the stored one, which is null when it is new
     */
    public static <C, K, T> ImportPlan<T> of(
            List<ImportRow<C>> rows, Function<C, K> key, Map<K, T> stored, BiFunction<C, T, T> build) {
        List<T> changes = new ArrayList<>();
        List<RowError> errors = new ArrayList<>();
        Set<K> seen = new HashSet<>();
        int created = 0;
        int unchanged = 0;
        for (ImportRow<C> row : rows) {
            ImportRow<T> built = row.then(value -> {
                if (!seen.add(key.apply(value))) {
                    throw new InvalidDataException("DUPLICATE_ROW", "An earlier row is about the same record");
                }
                return build.apply(value, stored.get(key.apply(value)));
            });
            if (!built.valid()) {
                errors.addAll(built.errors());
                continue;
            }
            T before = stored.get(key.apply(row.value()));
            if (built.value().equals(before)) {
                unchanged++;
                continue;
            }
            if (before == null) {
                created++;
            }
            changes.add(built.value());
        }
        return new ImportPlan<>(changes, created, changes.size() - created, unchanged, errors);
    }

    /** Saves the changes only if every row is correct and it is not a dry run. */
    public ImportReport run(boolean dryRun, Consumer<List<T>> save) {
        boolean apply = !dryRun && errors.isEmpty();
        if (apply) {
            save.accept(changes);
        }
        return new ImportReport(apply, created, updated, unchanged, errors);
    }
}
