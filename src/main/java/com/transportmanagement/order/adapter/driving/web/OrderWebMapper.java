package com.transportmanagement.order.adapter.driving.web;

import com.transportmanagement.api.model.OrderStatusDto;
import com.transportmanagement.api.model.TransportOrderDto;
import com.transportmanagement.api.model.TransportOrderInputDto;
import com.transportmanagement.api.model.TransportOrderPageDto;
import com.transportmanagement.order.application.port.driving.OrderCommand;
import com.transportmanagement.order.domain.OrderStatus;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.adapter.driving.web.TimeWindowWebMapper;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class, uses = TimeWindowWebMapper.class)
interface OrderWebMapper {

    TransportOrderDto toDto(TransportOrder order);

    TransportOrderPageDto toDto(PageResult<TransportOrder> page);

    OrderStatus toDomain(OrderStatusDto status);

    OrderCommand toCommand(TransportOrderInputDto input);
}
