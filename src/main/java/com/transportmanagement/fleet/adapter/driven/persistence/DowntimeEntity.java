package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.DowntimeReason;
import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "vehicle_downtime")
class DowntimeEntity extends BaseEntity {

    private long vehicleId;
    @Enumerated(EnumType.STRING)
    private DowntimeReason reason;
    private Instant startsAt;
    private Instant endsAt;
}
