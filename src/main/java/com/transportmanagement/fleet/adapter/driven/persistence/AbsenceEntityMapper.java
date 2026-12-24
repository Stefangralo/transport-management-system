package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.domain.DriverAbsence;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class)
interface AbsenceEntityMapper {

    DriverAbsence toDomain(AbsenceEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(DriverAbsence absence, @MappingTarget AbsenceEntity entity);
}
