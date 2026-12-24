package com.transportmanagement.shared.mapping;

import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.Country;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/** Value objects that several modules use. */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CommonMapper {

    default Code toCode(String value) {
        return value == null ? null : new Code(value);
    }

    default String fromValue(Code code) {
        return code == null ? null : code.value();
    }

    default Country toCountry(String value) {
        return value == null ? null : new Country(value);
    }

    default String fromValue(Country country) {
        return country == null ? null : country.code();
    }
}
