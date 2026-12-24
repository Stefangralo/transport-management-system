package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import com.transportmanagement.shared.domain.Temperature;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "vehicle")
class VehicleEntity extends BaseEntity {

    private String plate;
    @Enumerated(EnumType.STRING)
    private VehicleType type;
    private int grossWeightKg;
    private int payloadKg;
    private int palletSpaces;
    @Embedded
    private DimensionsEmbeddable dimensions;
    @ElementCollection
    @CollectionTable(name = "vehicle_temperature", joinColumns = @JoinColumn(name = "vehicle_id"))
    @Column(name = "temperature")
    @Enumerated(EnumType.STRING)
    private Set<Temperature> temperatures = new HashSet<>();
    private boolean tailLift;
    private long basePointId;
    private boolean active;
}
