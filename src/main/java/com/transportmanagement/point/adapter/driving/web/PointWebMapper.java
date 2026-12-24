package com.transportmanagement.point.adapter.driving.web;

import com.transportmanagement.api.model.OperationalPointDto;
import com.transportmanagement.api.model.OperationalPointInputDto;
import com.transportmanagement.api.model.OperationalPointPageDto;
import com.transportmanagement.api.model.PointTypeDto;
import com.transportmanagement.point.application.port.driving.PointCommand;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.point.mapping.TimeZoneIdMapper;
import com.transportmanagement.shared.adapter.driving.web.WeeklyHoursWebMapper;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class, uses = {TimeZoneIdMapper.class, WeeklyHoursWebMapper.class})
interface PointWebMapper {

    OperationalPointDto toDto(OperationalPoint point);

    OperationalPointPageDto toDto(PageResult<OperationalPoint> page);

    PointType toDomain(PointTypeDto type);

    PointCommand toCommand(OperationalPointInputDto input);
}
