package com.transportmanagement.order.adapter.driven.persistence;

import com.transportmanagement.order.domain.OrderStatus;
import com.transportmanagement.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "transport_order")
class OrderEntity extends BaseEntity {

    private String reference;
    @Embedded
    @AttributeOverride(name = "pointId", column = @Column(name = "pickup_point_id"))
    @AttributeOverride(name = "startsAt", column = @Column(name = "pickup_starts_at"))
    @AttributeOverride(name = "endsAt", column = @Column(name = "pickup_ends_at"))
    private StopEmbeddable pickup;
    @Embedded
    @AttributeOverride(name = "pointId", column = @Column(name = "delivery_point_id"))
    @AttributeOverride(name = "startsAt", column = @Column(name = "delivery_starts_at"))
    @AttributeOverride(name = "endsAt", column = @Column(name = "delivery_ends_at"))
    private StopEmbeddable delivery;
    @Embedded
    private LoadEmbeddable load;
    private String notes;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}
