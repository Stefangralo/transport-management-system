package com.transportmanagement.shared.domain;

import lombok.Getter;

/** Carries a stable code that clients can rely on; the message is for people. */
@Getter
public abstract class DomainException extends RuntimeException {

    private final String code;

    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }
}
