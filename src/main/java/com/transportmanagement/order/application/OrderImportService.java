package com.transportmanagement.order.application;

import com.transportmanagement.order.application.port.driven.OrderRepository;
import com.transportmanagement.order.application.port.driving.ImportOrdersUseCase;
import com.transportmanagement.order.application.port.driving.OrderCommand;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.shared.application.imports.ImportPlan;
import com.transportmanagement.shared.application.imports.ImportReport;
import com.transportmanagement.shared.application.imports.ImportRow;
import com.transportmanagement.shared.domain.Code;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class OrderImportService implements ImportOrdersUseCase {

    private final OrderRepository orders;
    private final FindPointsUseCase points;

    @Override
    public ImportReport importAll(List<ImportRow<OrderCommand>> rows, boolean dryRun) {
        Map<Code, TransportOrder> stored = orders
                .findByReferences(ImportRow.collect(rows, OrderCommand::reference)).stream()
                .collect(Collectors.toMap(TransportOrder::reference, Function.identity()));
        Set<Long> pointIds = new HashSet<>(ImportRow.collect(rows, command -> command.pickup().pointId()));
        pointIds.addAll(ImportRow.collect(rows, command -> command.delivery().pointId()));
        Map<Long, OperationalPoint> used = points.findByIds(pointIds);
        return ImportPlan.of(rows, OrderCommand::reference, stored, (command, before) -> build(command, before, used))
                .run(dryRun, orders::saveAll);
    }

    private static TransportOrder build(
            OrderCommand command, TransportOrder before, Map<Long, OperationalPoint> points) {
        if (before != null) {
            before.requireOpen();
        }
        TransportOrder order = before == null
                ? command.toOrder(null, null)
                : command.toOrder(before.id(), before.version());
        OrderRules.requireUsablePoints(order, before, points);
        return order;
    }
}
