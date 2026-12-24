package com.transportmanagement.point.adapter.driven.persistence;

import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.mapping.TimeZoneIdMapper;
import com.transportmanagement.shared.adapter.driven.persistence.WeeklyHoursEntityMapper;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, uses = {TimeZoneIdMapper.class, WeeklyHoursEntityMapper.class})
interface PointEntityMapper {

    OperationalPoint toDomain(PointEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(OperationalPoint point, @MappingTarget PointEntity entity);
}
