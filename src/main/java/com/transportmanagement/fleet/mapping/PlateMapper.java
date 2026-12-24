package com.transportmanagement.fleet.mapping;

import com.transportmanagement.fleet.domain.Plate;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlateMapper {

    default Plate toPlate(String value) {
        return value == null ? null : new Plate(value);
    }

    default String fromValue(Plate plate) {
        return plate == null ? null : plate.value();
    }
}
