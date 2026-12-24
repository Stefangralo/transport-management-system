package com.transportmanagement.fleet.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
class DimensionsEmbeddable {

    private int lengthMm;
    private int widthMm;
    private int heightMm;
}
