package com.transportmanagement.shared.adapter.driving.web.csv;

import com.transportmanagement.api.model.ImportReportDto;
import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class)
public interface ImportReportMapper {

    ImportReportDto toDto(ImportReport report);
}
