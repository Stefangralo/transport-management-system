package com.transportmanagement.order.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import java.time.Instant;
import lombok.Data;

@Data
@Embeddable
class StopEmbeddable {

    private long pointId;
    private Instant startsAt;
    private Instant endsAt;
}
