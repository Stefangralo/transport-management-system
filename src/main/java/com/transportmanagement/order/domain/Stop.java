package com.transportmanagement.order.domain;

import com.transportmanagement.shared.domain.TimeWindow;

/** @param window when the vehicle may arrive */
public record Stop(long pointId, TimeWindow window) {
}
