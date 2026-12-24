package com.transportmanagement.shared.domain;

/** The request is valid, but the existing data does not allow it. */
public class ConflictException extends DomainException {

    public ConflictException(String code, String message) {
        super(code, message);
    }
}
