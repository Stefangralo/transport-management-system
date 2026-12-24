package com.transportmanagement.order.application.port.driving;

import com.transportmanagement.order.application.OrderFilter;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;

public interface ManageOrdersUseCase {

    PageResult<TransportOrder> list(OrderFilter filter, PageQuery page);

    TransportOrder get(long id);

    TransportOrder create(OrderCommand command);

    /** Only while it is open. */
    TransportOrder update(long id, OrderCommand command);

    /** Cancelling it again changes nothing. */
    TransportOrder cancel(long id);
}
