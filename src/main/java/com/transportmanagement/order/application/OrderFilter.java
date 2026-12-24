package com.transportmanagement.order.application;

import com.transportmanagement.order.domain.OrderStatus;
import java.time.Instant;

/**
 * Null values match everything.
 *
 * @param from first moment at which the pickup window can start
 * @param to   the window starts before this moment
 */
public record OrderFilter(
        String text, OrderStatus status, Long pickupPointId, Long deliveryPointId, Instant from, Instant to) {
}
