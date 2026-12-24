package com.transportmanagement.point.mapping;

import com.transportmanagement.point.domain.TimeZoneId;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TimeZoneIdMapper {

    default TimeZoneId toTimeZoneId(String value) {
        return value == null ? null : new TimeZoneId(value);
    }

    default String fromValue(TimeZoneId timeZoneId) {
        return timeZoneId == null ? null : timeZoneId.value();
    }
}
