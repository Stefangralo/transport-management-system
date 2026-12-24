package com.transportmanagement.shared.application.imports;

/** @param field column with the problem; null when it is about the whole row */
public record RowError(int line, String field, String code, String message) {
}
