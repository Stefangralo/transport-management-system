package com.transportmanagement.fleet.domain;

import java.time.LocalDate;

/** @param expiresOn last day it is valid */
public record Licence(LicenceCategory category, LocalDate expiresOn) {
}
