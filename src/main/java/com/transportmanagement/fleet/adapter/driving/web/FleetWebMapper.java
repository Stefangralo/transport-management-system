package com.transportmanagement.fleet.adapter.driving.web;

import com.transportmanagement.api.model.DriverAbsenceDto;
import com.transportmanagement.api.model.DriverAbsenceInputDto;
import com.transportmanagement.api.model.DriverDto;
import com.transportmanagement.api.model.DriverInputDto;
import com.transportmanagement.api.model.DriverPageDto;
import com.transportmanagement.api.model.LicenceCategoryDto;
import com.transportmanagement.api.model.VehicleDowntimeDto;
import com.transportmanagement.api.model.VehicleDowntimeInputDto;
import com.transportmanagement.api.model.VehicleDto;
import com.transportmanagement.api.model.VehicleInputDto;
import com.transportmanagement.api.model.VehiclePageDto;
import com.transportmanagement.api.model.VehicleTypeDto;
import com.transportmanagement.fleet.application.port.driving.AbsenceCommand;
import com.transportmanagement.fleet.application.port.driving.DowntimeCommand;
import com.transportmanagement.fleet.application.port.driving.DriverCommand;
import com.transportmanagement.fleet.application.port.driving.VehicleCommand;
import com.transportmanagement.fleet.domain.Driver;
import com.transportmanagement.fleet.domain.DriverAbsence;
import com.transportmanagement.fleet.domain.LicenceCategory;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleDowntime;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.fleet.mapping.PlateMapper;
import com.transportmanagement.shared.adapter.driving.web.TimeWindowWebMapper;
import com.transportmanagement.shared.adapter.driving.web.WeeklyHoursWebMapper;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.mapping.MappingConfig;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MappingConfig.class,
        uses = {PlateMapper.class, WeeklyHoursWebMapper.class, TimeWindowWebMapper.class})
interface FleetWebMapper {

    @Mapping(target = "requiredLicence", expression = "java(toDto(vehicle.requiredLicence()))")
    VehicleDto toDto(Vehicle vehicle);

    VehiclePageDto toVehiclePage(PageResult<Vehicle> page);

    LicenceCategoryDto toDto(LicenceCategory category);

    VehicleType toDomain(VehicleTypeDto type);

    VehicleCommand toCommand(VehicleInputDto input);

    VehicleDowntimeDto toDto(VehicleDowntime downtime);

    List<VehicleDowntimeDto> toDowntimes(List<VehicleDowntime> downtimes);

    DowntimeCommand toCommand(VehicleDowntimeInputDto input);

    DriverDto toDto(Driver driver);

    DriverPageDto toDriverPage(PageResult<Driver> page);

    DriverCommand toCommand(DriverInputDto input);

    DriverAbsenceDto toDto(DriverAbsence absence);

    List<DriverAbsenceDto> toAbsences(List<DriverAbsence> absences);

    AbsenceCommand toCommand(DriverAbsenceInputDto input);
}
