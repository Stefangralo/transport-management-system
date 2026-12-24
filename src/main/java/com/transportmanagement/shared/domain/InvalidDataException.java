package com.transportmanagement.shared.domain;

public class InvalidDataException extends DomainException {

    public InvalidDataException(String code, String message) {
        super(code, message);
    }
}
