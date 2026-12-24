package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.mapping.PlateMapper;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, uses = PlateMapper.class)
interface VehicleEntityMapper {

    Vehicle toDomain(VehicleEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(Vehicle vehicle, @MappingTarget VehicleEntity entity);
}
