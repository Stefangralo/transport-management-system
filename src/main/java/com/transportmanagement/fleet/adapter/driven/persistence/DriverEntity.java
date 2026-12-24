package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import com.transportmanagement.shared.adapter.driven.persistence.WeeklySlotEmbeddable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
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
@Table(name = "driver")
class DriverEntity extends BaseEntity {

    private String code;
    private String name;
    private long basePointId;
    @ElementCollection
    @CollectionTable(name = "driver_licence", joinColumns = @JoinColumn(name = "driver_id"))
    private Set<LicenceEmbeddable> licences = new HashSet<>();
    @ElementCollection
    @CollectionTable(name = "driver_vehicle", joinColumns = @JoinColumn(name = "driver_id"))
    @Column(name = "vehicle_id")
    private Set<Long> vehicleIds = new HashSet<>();
    @ElementCollection
    @CollectionTable(name = "driver_shift", joinColumns = @JoinColumn(name = "driver_id"))
    private Set<WeeklySlotEmbeddable> shifts = new HashSet<>();
    private boolean active;
}
