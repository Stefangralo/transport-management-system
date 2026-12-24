package com.transportmanagement.order.application.port.driving;

import com.transportmanagement.order.domain.Load;
import com.transportmanagement.order.domain.OrderStatus;
import com.transportmanagement.order.domain.Stop;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.domain.Code;

/** @param version the one that was read; only updates need it */
public record OrderCommand(Code reference, Stop pickup, Stop delivery, Load load, String notes, Long version) {

    public TransportOrder toOrder(Long id, Long version) {
        return new TransportOrder(id, version, reference, pickup, delivery, load, notes, OrderStatus.OPEN);
    }
}
