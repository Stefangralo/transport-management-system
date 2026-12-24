package com.transportmanagement.order.adapter.driven.persistence;

import com.transportmanagement.order.application.OrderFilter;
import com.transportmanagement.order.application.port.driven.OrderRepository;
import com.transportmanagement.order.domain.TransportOrder;
import com.transportmanagement.shared.adapter.driven.persistence.EntityStore;
import com.transportmanagement.shared.adapter.driven.persistence.Queries;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
class OrderPersistenceAdapter implements OrderRepository {

    private final OrderJpaRepository jpa;
    private final OrderEntityMapper mapper;
    private final EntityStore<TransportOrder, OrderEntity> store;

    OrderPersistenceAdapter(OrderJpaRepository jpa, OrderEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, OrderEntity::new, TransportOrder::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public PageResult<TransportOrder> find(OrderFilter filter, PageQuery page) {
        Specification<OrderEntity> where = Queries.<OrderEntity>contains(filter.text(), "reference", "notes")
                .and(Queries.equal("status", filter.status()))
                .and(Queries.equal("pickup.pointId", filter.pickupPointId()))
                .and(Queries.equal("delivery.pointId", filter.deliveryPointId()))
                .and(Queries.from("pickup.startsAt", filter.from()))
                .and(Queries.before("pickup.startsAt", filter.to()));
        return Queries.result(
                jpa.findAll(where, Queries.pageable(page, "pickup.startsAt", "reference")), mapper::toDomain);
    }

    @Override
    public Optional<TransportOrder> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<TransportOrder> findByReferences(Collection<Code> references) {
        return jpa.findByReferenceIn(references.stream().map(Code::value).toList()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByReference(Code reference) {
        return jpa.existsByReference(reference.value());
    }

    @Override
    public TransportOrder save(TransportOrder order) {
        return store.save(order);
    }

    @Override
    public void saveAll(List<TransportOrder> orders) {
        store.saveAll(orders);
    }
}
