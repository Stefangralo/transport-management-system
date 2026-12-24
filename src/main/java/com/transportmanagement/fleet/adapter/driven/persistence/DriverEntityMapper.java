package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.shared.adapter.driven.persistence.WeeklyHoursEntityMapper;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, uses = WeeklyHoursEntityMapper.class)
interface DriverEntityMapper {

    Driver toDomain(DriverEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(Driver driver, @MappingTarget DriverEntity entity);
}
