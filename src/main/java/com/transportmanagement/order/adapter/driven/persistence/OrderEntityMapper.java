package com.transportmanagement.order.adapter.driven.persistence;

import com.transportmanagement.order.domain.Stop;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.domain.TimeWindow;
import com.transportmanagement.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, imports = TimeWindow.class)
interface OrderEntityMapper {

    TransportOrder toDomain(OrderEntity entity);

    @Mapping(target = "window", expression = "java(new TimeWindow(stop.getStartsAt(), stop.getEndsAt()))")
    Stop toDomain(StopEmbeddable stop);

    /** The id and the timestamps belong to the entity. */
    void copy(TransportOrder order, @MappingTarget OrderEntity entity);

    @Mapping(target = "startsAt", source = "window.from")
    @Mapping(target = "endsAt", source = "window.to")
    StopEmbeddable toEmbeddable(Stop stop);
}
