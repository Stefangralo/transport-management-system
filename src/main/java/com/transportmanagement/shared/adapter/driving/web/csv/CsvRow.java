package com.transportmanagement.shared.adapter.driving.web.csv;

import com.transportmanagement.shared.application.imports.RowError;
import com.transportmanagement.shared.domain.InvalidDataException;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVRecord;

/** Reads the cells of a row by column name and remembers the ones that are wrong. Empty cells are null. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class CsvRow {

    @Getter
    private final int line;
    private final CSVRecord cells;
    @Getter(AccessLevel.PACKAGE)
    private final List<RowError> errors = new ArrayList<>();

    public String text(String column) {
        String text = cells.get(column).trim();
        return text.isEmpty() ? null : text;
    }

    public Integer integer(String column) {
        return parse(column, Integer::valueOf, "must be a whole number");
    }

    public Double decimal(String column) {
        return parse(column, text -> new BigDecimal(text).doubleValue(), "must be a number");
    }

    public Boolean bool(String column) {
        return parse(column, text -> switch (text.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(text);
        }, "must be true or false");
    }

    /** Same as parse, for cells with several values. An empty cell is an empty list. */
    public <T> List<T> parseList(String column, Function<String, List<T>> parser, String message) {
        List<T> values = parse(column, parser, message);
        return values == null ? List.of() : values;
    }

    /** The id of the record that the cell names. The cell cannot be empty. */
    public <K> Long reference(String column, Function<String, K> key, Map<K, Long> ids, String message) {
        return require(column, text -> CsvCells.known(ids, key.apply(text)), message);
    }

    /** Same as parse, but the cell cannot be empty. */
    public <T> T require(String column, Function<String, T> parser, String message) {
        if (text(column) == null) {
            fail(column, "must not be empty");
        }
        return parse(column, parser, message);
    }

    /** @param parser throws one of the usual exceptions for wrong values when the text is wrong */
    public <T> T parse(String column, Function<String, T> parser, String message) {
        String text = text(column);
        if (text == null) {
            return null;
        }
        try {
            return parser.apply(text);
        } catch (IllegalArgumentException | DateTimeException | InvalidDataException e) {
            fail(column, message);
            return null;
        }
    }

    void fail(String column, String message) {
        if (errors.stream().noneMatch(error -> Objects.equals(column, error.field()))) {
            errors.add(new RowError(line, column, "INVALID_FIELD", message));
        }
    }
}
