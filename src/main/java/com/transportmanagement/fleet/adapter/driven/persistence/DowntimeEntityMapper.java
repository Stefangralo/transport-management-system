package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.VehicleDowntime;
import com.transportmanagement.shared.domain.TimeWindow;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, imports = TimeWindow.class)
interface DowntimeEntityMapper {

    @Mapping(target = "window", expression = "java(new TimeWindow(entity.getStartsAt(), entity.getEndsAt()))")
    VehicleDowntime toDomain(DowntimeEntity entity);

    /** The id and the timestamps belong to the entity. */
    @Mapping(target = "startsAt", source = "window.from")
    @Mapping(target = "endsAt", source = "window.to")
    void copy(VehicleDowntime downtime, @MappingTarget DowntimeEntity entity);
}
