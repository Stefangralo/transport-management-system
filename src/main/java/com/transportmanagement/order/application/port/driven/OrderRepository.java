package com.transportmanagement.order.application.port.driven;

import com.transportmanagement.order.application.OrderFilter;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    /** Sorted by the start of the pickup, then by reference. */
    PageResult<TransportOrder> find(OrderFilter filter, PageQuery page);

    Optional<TransportOrder> findById(long id);

    List<TransportOrder> findByReferences(Collection<Code> references);

    boolean existsByReference(Code reference);

    /** Inserts when the id is null; otherwise updates. */
    TransportOrder save(TransportOrder order);

    /** Same as save, for many at once. */
    void saveAll(List<TransportOrder> orders);
}
