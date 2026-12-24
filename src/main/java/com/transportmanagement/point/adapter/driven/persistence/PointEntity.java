package com.transportmanagement.point.adapter.driven.persistence;

import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import com.transportmanagement.shared.adapter.driven.persistence.WeeklySlotEmbeddable;
import jakarta.persistence.CollectionTable;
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
@Table(name = "operational_point")
class PointEntity extends BaseEntity {

    private String code;
    private String name;
    @Enumerated(EnumType.STRING)
    private PointType type;
    @Embedded
    private AddressEmbeddable address;
    @Embedded
    private CoordinatesEmbeddable coordinates;
    private String timezone;
    @ElementCollection
    @CollectionTable(name = "operational_point_hours", joinColumns = @JoinColumn(name = "point_id"))
    private Set<WeeklySlotEmbeddable> openingHours = new HashSet<>();
    @Embedded
    private AccessEmbeddable access;
    private boolean active;
}
