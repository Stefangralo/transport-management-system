package com.transportmanagement.order.adapter.driven.persistence;

import com.transportmanagement.shared.domain.Temperature;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
@Embeddable
class LoadEmbeddable {

    private int pallets;
    private int weightKg;
    @Enumerated(EnumType.STRING)
    private Temperature temperature;
}
