package com.transportmanagement.shared.adapter.driven.persistence;

import com.transportmanagement.shared.domain.WeeklyHours;
import com.transportmanagement.shared.domain.WeeklySlot;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WeeklyHoursEntityMapper {

    default WeeklyHours toWeeklyHours(Set<WeeklySlotEmbeddable> slots) {
        return new WeeklyHours(slots.stream()
                .map(slot -> new WeeklySlot(slot.getDay(), slot.getFrom(), slot.getTo()))
                .toList());
    }

    default Set<WeeklySlotEmbeddable> toEmbeddables(WeeklyHours hours) {
        return hours.slots().stream()
                .map(slot -> new WeeklySlotEmbeddable(slot.day(), slot.from(), slot.to()))
                .collect(Collectors.toCollection(HashSet::new));
    }
}
