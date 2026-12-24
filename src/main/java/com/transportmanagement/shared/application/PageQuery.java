package com.transportmanagement.shared.application;

import com.transportmanagement.shared.domain.InvalidDataException;

/** Pages start at 0. */
public record PageQuery(int page, int size) {

    private static final int MAX_PAGE = 1_000_000;
    private static final int MAX_SIZE = 200;

    public PageQuery {
        if (page < 0 || page > MAX_PAGE || size < 1 || size > MAX_SIZE) {
            throw new InvalidDataException("INVALID_PAGE",
                    "page goes from 0 to " + MAX_PAGE + " and size from 1 to " + MAX_SIZE);
        }
    }
}
