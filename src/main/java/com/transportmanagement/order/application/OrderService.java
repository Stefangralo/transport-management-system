package com.transportmanagement.order.application;

import com.transportmanagement.order.application.port.driven.OrderRepository;
import com.transportmanagement.order.application.port.driving.ManageOrdersUseCase;
import com.transportmanagement.order.application.port.driving.OrderCommand;
import com.transportmanagement.order.domain.OrderStatus;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class OrderService implements ManageOrdersUseCase {

    private final OrderRepository orders;
    private final FindPointsUseCase points;

    @Override
    @Transactional(readOnly = true)
    public PageResult<TransportOrder> list(OrderFilter filter, PageQuery page) {
        return orders.find(filter, page);
    }

    @Override
    @Transactional(readOnly = true)
    public TransportOrder get(long id) {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }

    @Override
    public TransportOrder create(OrderCommand command) {
        requireFreeReference(command);
        TransportOrder order = command.toOrder(null, null);
        requireUsablePoints(order, null);
        return orders.save(order);
    }

    @Override
    public TransportOrder update(long id, OrderCommand command) {
        TransportOrder current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        current.requireOpen();
        if (!current.reference().equals(command.reference())) {
            requireFreeReference(command);
        }
        TransportOrder updated = command.toOrder(id, current.version());
        requireUsablePoints(updated, current);
        return updated.equals(current) ? current : orders.save(updated);
    }

    @Override
    public TransportOrder cancel(long id) {
        TransportOrder current = get(id);
        return current.status() == OrderStatus.CANCELLED ? current : orders.save(current.cancel());
    }

    private void requireUsablePoints(TransportOrder order, TransportOrder before) {
        OrderRules.requireUsablePoints(order, before,
                points.findByIds(List.of(order.pickup().pointId(), order.delivery().pointId())));
    }

    private void requireFreeReference(OrderCommand command) {
        if (orders.existsByReference(command.reference())) {
            throw new ConflictException("DUPLICATE_REFERENCE",
                    "There is already an order with reference " + command.reference());
        }
    }
}
