package com.transportmanagement.shared.application.imports;

import com.transportmanagement.shared.domain.DomainException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** A line of the file: either its value or what is wrong with it. */
public record ImportRow<T>(int line, T value, List<RowError> errors) {

    public static <T> ImportRow<T> of(int line, T value) {
        return new ImportRow<>(line, value, List.of());
    }

    public static <T> ImportRow<T> failed(int line, List<RowError> errors) {
        return new ImportRow<>(line, null, errors);
    }

    /** Different values of a field in the valid rows, such as all their codes. */
    public static <T, R> Set<R> collect(List<ImportRow<T>> rows, Function<T, R> field) {
        return rows.stream()
                .filter(ImportRow::valid)
                .map(row -> field.apply(row.value()))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public boolean valid() {
        return errors.isEmpty();
    }

    /** Applies the step to a valid row. A broken business rule becomes an error of the row. */
    public <R> ImportRow<R> then(Function<T, R> step) {
        if (!valid()) {
            return failed(line, errors);
        }
        try {
            return of(line, step.apply(value));
        } catch (DomainException e) {
            return failed(line, List.of(new RowError(line, null, e.getCode(), e.getMessage())));
        }
    }
}
