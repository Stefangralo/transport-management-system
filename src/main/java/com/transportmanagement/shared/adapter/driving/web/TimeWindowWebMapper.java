package com.transportmanagement.shared.adapter.driving.web;

import com.transportmanagement.api.model.TimeWindowDto;
import com.transportmanagement.shared.domain.TimeWindow;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/** Any offset is accepted; answers are always in UTC. */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TimeWindowWebMapper {

    default TimeWindow toWindow(TimeWindowDto window) {
        return new TimeWindow(window.getFrom().toInstant(), window.getTo().toInstant());
    }

    default TimeWindowDto toDto(TimeWindow window) {
        return new TimeWindowDto(window.from().atOffset(ZoneOffset.UTC), window.to().atOffset(ZoneOffset.UTC));
    }

    default Instant toInstant(OffsetDateTime time) {
        return time == null ? null : time.toInstant();
    }
}
