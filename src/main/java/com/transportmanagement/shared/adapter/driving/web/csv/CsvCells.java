package com.transportmanagement.shared.adapter.driving.web.csv;

import com.transportmanagement.api.model.WeekdayDto;
import com.transportmanagement.api.model.WeeklySlotDto;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import lombok.experimental.UtilityClass;

/** Cells that hold several values, separated by "|". Wrong text throws IllegalArgumentException. */
@UtilityClass
public class CsvCells {

    public static final String HOURS_HELP = "must look like MON-FRI 06:00-14:00|SAT 08:00-12:00";

    private static final Pattern HOURS =
            Pattern.compile("([A-Z]{3})(?:-([A-Z]{3}))? (\\d{2}:\\d{2})-(\\d{2}:\\d{2})");

    public <T> List<T> list(String cell, Function<String, T> parser) {
        return Arrays.stream(cell.split("\\|", -1)).map(String::trim).map(parser).toList();
    }

    public <K> Long known(Map<K, Long> ids, K key) {
        Long id = ids.get(key);
        if (id == null) {
            throw new IllegalArgumentException(key + " does not exist");
        }
        return id;
    }

    /** "MON-FRI 06:00-14:00" stands for five slots. A range can go over the weekend, as in SAT-MON. */
    public List<WeeklySlotDto> weeklyHours(String cell) {
        return list(cell.toUpperCase(Locale.ROOT), CsvCells::slots).stream().flatMap(Function.identity()).toList();
    }

    private Stream<WeeklySlotDto> slots(String text) {
        Matcher parts = HOURS.matcher(text);
        if (!parts.matches()) {
            throw new IllegalArgumentException(text);
        }
        int first = day(parts.group(1));
        int last = parts.group(2) == null ? first : day(parts.group(2));
        return IntStream.rangeClosed(first, last < first ? last + 7 : last)
                .mapToObj(day -> new WeeklySlotDto(
                        WeekdayDto.values()[day % 7], parts.group(3), parts.group(4)));
    }

    private int day(String abbreviation) {
        for (WeekdayDto day : WeekdayDto.values()) {
            if (day.name().startsWith(abbreviation)) {
                return day.ordinal();
            }
        }
        throw new IllegalArgumentException(abbreviation);
    }
}
