package com.transportmanagement.order.adapter.driving.web;

import com.transportmanagement.api.OrdersApi;
import com.transportmanagement.api.model.ImportReportDto;
import com.transportmanagement.api.model.OrderStatusDto;
import com.transportmanagement.api.model.TransportOrderDto;
import com.transportmanagement.api.model.TransportOrderInputDto;
import com.transportmanagement.api.model.TransportOrderPageDto;
import com.transportmanagement.order.application.OrderFilter;
import com.transportmanagement.order.application.port.driving.ImportOrdersUseCase;
import com.transportmanagement.order.application.port.driving.ManageOrdersUseCase;
import com.transportmanagement.shared.adapter.driving.web.TimeWindowWebMapper;
import com.transportmanagement.shared.adapter.driving.web.csv.ImportReportMapper;
import com.transportmanagement.shared.application.PageQuery;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class OrderController implements OrdersApi {

    private final ManageOrdersUseCase orders;
    private final ImportOrdersUseCase imports;
    private final OrderWebMapper mapper;
    private final TimeWindowWebMapper times;
    private final OrderCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<TransportOrderPageDto> listOrders(
            String q, OrderStatusDto status, Long pickupPointId, Long deliveryPointId,
            OffsetDateTime from, OffsetDateTime to, Integer page, Integer size) {
        OrderFilter filter = new OrderFilter(q, mapper.toDomain(status), pickupPointId, deliveryPointId,
                times.toInstant(from), times.toInstant(to));
        return ResponseEntity.ok(mapper.toDto(orders.list(filter, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<TransportOrderDto> getOrder(Long id) {
        return ResponseEntity.ok(mapper.toDto(orders.get(id)));
    }

    @Override
    public ResponseEntity<TransportOrderDto> createOrder(TransportOrderInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(orders.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<TransportOrderDto> updateOrder(Long id, TransportOrderInputDto input) {
        return ResponseEntity.ok(mapper.toDto(orders.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<TransportOrderDto> cancelOrder(Long id) {
        return ResponseEntity.ok(mapper.toDto(orders.cancel(id)));
    }

    @Override
    public ResponseEntity<ImportReportDto> importOrders(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
