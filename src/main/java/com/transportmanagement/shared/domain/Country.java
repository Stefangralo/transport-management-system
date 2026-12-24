package com.transportmanagement.shared.domain;

import java.util.Locale;
import java.util.Set;

/** ISO 3166-1 alpha-2 country. */
public record Country(String code) {

    private static final Set<String> KNOWN = Set.of(Locale.getISOCountries());

    public Country {
        code = code.trim().toUpperCase(Locale.ROOT);
        if (!KNOWN.contains(code)) {
            throw new InvalidDataException("UNKNOWN_COUNTRY", "Unknown country " + code);
        }
    }

    @Override
    public String toString() {
        return code;
    }
}
