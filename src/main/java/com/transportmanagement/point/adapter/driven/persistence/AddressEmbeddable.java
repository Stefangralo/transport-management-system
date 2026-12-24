package com.transportmanagement.point.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
class AddressEmbeddable {

    private String street;
    private String postalCode;
    private String city;
    private String country;
}
