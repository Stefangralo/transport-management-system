package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.LicenceCategory;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDate;
import lombok.Data;

@Data
@Embeddable
class LicenceEmbeddable {

    @Enumerated(EnumType.STRING)
    private LicenceCategory category;
    private LocalDate expiresOn;
}
