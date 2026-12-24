package com.transportmanagement.fleet.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import java.util.Locale;
import java.util.regex.Pattern;

/** Registration number. Kept without spaces or hyphens, so "test 0001" and "TEST-0001" are the same. */
public record Plate(String value) {

    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");
    private static final Pattern VALID = Pattern.compile("[A-Z0-9]{2,12}");

    public Plate {
        value = SEPARATORS.matcher(value).replaceAll("").toUpperCase(Locale.ROOT);
        if (!VALID.matcher(value).matches()) {
            throw new InvalidDataException("INVALID_PLATE", "A plate has from 2 to 12 letters and digits");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
