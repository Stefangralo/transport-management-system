package com.transportmanagement.shared.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/** Business identifier (point code, order reference...). Kept in upper case, so "st-01" and "ST-01" are the same. */
public record Code(String value) {

    private static final Pattern VALID = Pattern.compile("[A-Z0-9][A-Z0-9_-]{0,39}");

    public Code {
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!VALID.matcher(value).matches()) {
            throw new InvalidDataException("INVALID_CODE",
                    "A code has up to 40 letters, digits, hyphens or underscores, and starts with a letter or digit");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
