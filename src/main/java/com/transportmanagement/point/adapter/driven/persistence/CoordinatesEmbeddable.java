package com.transportmanagement.point.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
class CoordinatesEmbeddable {

    private double latitude;
    private double longitude;
}
