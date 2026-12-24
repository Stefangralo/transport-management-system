package com.transportmanagement.shared.domain;

import lombok.experimental.UtilityClass;

/** Optimistic locking: whoever edits a record says which version they were looking at. */
@UtilityClass
public class Versions {

    public void requireCurrent(Long seen, Long current) {
        if (seen == null) {
            throw new InvalidDataException("VERSION_REQUIRED", "An update needs the version that was read");
        }
        if (!seen.equals(current)) {
            throw new ConflictException("STALE_VERSION",
                    "It has changed since version " + seen + "; the current version is " + current);
        }
    }
}
