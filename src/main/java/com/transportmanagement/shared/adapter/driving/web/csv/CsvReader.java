package com.transportmanagement.shared.adapter.driving.web.csv;

import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.application.imports.RowError;
import com.transportmanagement.shared.domain.InvalidDataException;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * Turns a CSV file into commands. Each row goes through the same validation as the JSON of the API.
 * The file is UTF-8, separated by commas or semicolons, and its first line names the columns, in any order.
 */
@Component
@RequiredArgsConstructor
public class CsvReader {

    private static final int MAX_ROWS = 10_000;
    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private final Validator validator;

    /**
     * @param columns   the file must have exactly these, so that a forgotten one cannot erase data
     * @param toInput   reads the row into the input object of the API
     * @param toCommand runs only when the input is valid
     */
    public <I, C> List<ImportRow<C>> read(
            Resource file, List<String> columns, Function<CsvRow, I> toInput, BiFunction<CsvRow, I, C> toCommand) {
        String text = decode(file);
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(delimiter(text))
                .setIgnoreEmptyLines(false)
                .setTrim(true)
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();
        try (CSVParser parser = CSVParser.parse(new StringReader(text), format)) {
            requireColumns(parser.getHeaderNames(), columns);
            List<ImportRow<C>> rows = new ArrayList<>();
            Iterator<CSVRecord> records = parser.iterator();
            int line = (int) parser.getCurrentLineNumber() + 1;
            while (records.hasNext()) {
                CSVRecord cells = records.next();
                if (!isBlank(cells)) {
                    if (rows.size() == MAX_ROWS) {
                        throw invalid("A file can have up to " + MAX_ROWS + " rows");
                    }
                    rows.add(row(cells, line, columns, toInput, toCommand));
                }
                line = (int) parser.getCurrentLineNumber() + 1;
            }
            return rows;
        } catch (IOException | UncheckedIOException | IllegalArgumentException | IllegalStateException e) {
            throw invalid("The file is not valid CSV: " + e.getMessage());
        }
    }

    private <I, C> ImportRow<C> row(
            CSVRecord cells, int line, List<String> columns,
            Function<CsvRow, I> toInput, BiFunction<CsvRow, I, C> toCommand) {
        CsvRow row = new CsvRow(line, cells);
        if (cells.size() != columns.size()) {
            return ImportRow.failed(line, List.of(new RowError(line, null, "WRONG_CELL_COUNT",
                    "The row has " + cells.size() + " values instead of " + columns.size())));
        }
        I input = toInput.apply(row);
        validator.validate(input).forEach(violation -> {
            String field = lastNode(violation.getPropertyPath());
            if (columns.contains(field)) {
                row.fail(field, violation.getMessage());
            } else if (row.getErrors().isEmpty()) {
                // The field has another name in the file, and the row did not notice the problem while reading it.
                row.fail(null, violation.getPropertyPath() + " " + violation.getMessage());
            }
        });
        return row.getErrors().isEmpty()
                ? ImportRow.of(line, input).then(valid -> toCommand.apply(row, valid))
                : ImportRow.failed(line, row.getErrors());
    }

    private static String decode(Resource file) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .decode(ByteBuffer.wrap(file.getContentAsByteArray()))
                    .toString();
            return text.startsWith(BYTE_ORDER_MARK) ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            throw invalid("The file is not UTF-8");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Spreadsheets in many European languages export with semicolons. */
    private static char delimiter(String text) {
        String header = text.lines().findFirst().orElse("");
        return header.contains(";") ? ';' : ',';
    }

    private static void requireColumns(List<String> found, List<String> expected) {
        Set<String> missing = new HashSet<>(expected);
        found.forEach(missing::remove);
        if (!missing.isEmpty() || found.size() != expected.size()) {
            throw invalid("The columns must be " + String.join(", ", expected));
        }
    }

    private static boolean isBlank(CSVRecord cells) {
        return cells.size() == 1 && cells.get(0).isBlank();
    }

    private static String lastNode(Path path) {
        String name = "";
        for (Path.Node node : path) {
            name = node.getName();
        }
        return name;
    }

    private static InvalidDataException invalid(String message) {
        return new InvalidDataException("INVALID_CSV", message);
    }
}
