package com.transportmanagement.point.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
class AccessEmbeddable {

    private boolean loadingDock;
    private Integer maxLengthMm;
    private Integer maxHeightMm;
    private Integer maxGrossWeightKg;
}
