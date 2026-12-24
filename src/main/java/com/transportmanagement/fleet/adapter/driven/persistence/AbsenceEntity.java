package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.AbsenceReason;
import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "driver_absence")
class AbsenceEntity extends BaseEntity {

    private long driverId;
    @Enumerated(EnumType.STRING)
    private AbsenceReason reason;
    @Column(name = "starts_on")
    private LocalDate from;
    @Column(name = "ends_on")
    private LocalDate to;
}
