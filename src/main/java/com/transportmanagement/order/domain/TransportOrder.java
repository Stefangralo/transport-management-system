package com.transportmanagement.order.domain;

import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.InvalidDataException;

/** A request to take goods from one operational point to another. */
public record TransportOrder(
        Long id,
        Long version,
        Code reference,
        Stop pickup,
        Stop delivery,
        Load load,
        String notes,
        OrderStatus status) {

    public TransportOrder {
        if (pickup.pointId() == delivery.pointId()) {
            throw new InvalidDataException("SAME_POINT", "The goods must go to a different point");
        }
        if (!delivery.window().to().isAfter(pickup.window().from())) {
            throw new InvalidDataException("DELIVERY_BEFORE_PICKUP", "The delivery ends before the pickup starts");
        }
    }

    public void requireOpen() {
        if (status != OrderStatus.OPEN) {
            throw new ConflictException("ORDER_NOT_OPEN", "Order " + reference + " is " + status);
        }
    }

    public TransportOrder cancel() {
        return new TransportOrder(id, version, reference, pickup, delivery, load, notes, OrderStatus.CANCELLED);
    }
}
