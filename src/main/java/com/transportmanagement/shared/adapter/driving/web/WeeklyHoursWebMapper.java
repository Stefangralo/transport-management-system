package com.transportmanagement.shared.adapter.driving.web;

import com.transportmanagement.api.model.WeekdayDto;
import com.transportmanagement.api.model.WeeklySlotDto;
import com.transportmanagement.shared.domain.WeeklyHours;
import com.transportmanagement.shared.domain.WeeklySlot;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WeeklyHoursWebMapper {

    default WeeklyHours toWeeklyHours(List<WeeklySlotDto> slots) {
        return new WeeklyHours(slots.stream()
                .map(slot -> new WeeklySlot(DayOfWeek.valueOf(slot.getDay().name()),
                        LocalTime.parse(slot.getFrom()), LocalTime.parse(slot.getTo())))
                .toList());
    }

    default List<WeeklySlotDto> toDto(WeeklyHours hours) {
        return hours.slots().stream()
                .map(slot -> new WeeklySlotDto(WeekdayDto.valueOf(slot.day().name()),
                        slot.from().toString(), slot.to().toString()))
                .toList();
    }
}
