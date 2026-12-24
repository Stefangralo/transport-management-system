package com.transportmanagement.point.domain;

import com.transportmanagement.shared.domain.Country;

public record Address(String street, String postalCode, String city, Country country) {
}
