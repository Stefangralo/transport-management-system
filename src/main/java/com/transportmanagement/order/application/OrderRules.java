package com.transportmanagement.order.application;

import com.transportmanagement.order.domain.Stop;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.InvalidDataException;
import java.util.Map;
import lombok.experimental.UtilityClass;

@UtilityClass
class OrderRules {

    /**
     * A closed point takes no new orders, but the ones that already go there can still be edited.
     *
     * @param before null when the order is new
     * @param points by id, at least the ones of the order
     */
    void requireUsablePoints(TransportOrder order, TransportOrder before, Map<Long, OperationalPoint> points) {
        requireUsable(order.pickup(), before == null ? null : before.pickup(), points);
        requireUsable(order.delivery(), before == null ? null : before.delivery(), points);
    }

    private void requireUsable(Stop stop, Stop before, Map<Long, OperationalPoint> points) {
        OperationalPoint point = points.get(stop.pointId());
        if (point == null) {
            throw new InvalidDataException("UNKNOWN_POINT",
                    "Operational point " + stop.pointId() + " does not exist");
        }
        boolean moved = before == null || before.pointId() != stop.pointId();
        if (moved && !point.active()) {
            throw new ConflictException("INACTIVE_POINT", "Operational point " + point.code() + " is not active");
        }
    }
}
