package com.transportmanagement.point.adapter.driven.persistence;

import com.transportmanagement.point.application.port.driven.PointRepository;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.shared.adapter.driven.persistence.EntityStore;
import com.transportmanagement.shared.adapter.driven.persistence.Queries;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
class PointPersistenceAdapter implements PointRepository {

    private final PointJpaRepository jpa;
    private final PointEntityMapper mapper;
    private final EntityStore<OperationalPoint, PointEntity> store;

    PointPersistenceAdapter(PointJpaRepository jpa, PointEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, PointEntity::new, OperationalPoint::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public PageResult<OperationalPoint> find(String text, PointType type, Boolean active, PageQuery page) {
        Specification<PointEntity> filter = Queries.<PointEntity>contains(text, "code", "name", "address.city")
                .and(Queries.equal("type", type))
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "code")), mapper::toDomain);
    }

    @Override
    public Optional<OperationalPoint> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<OperationalPoint> findByIds(Collection<Long> ids) {
        return jpa.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<OperationalPoint> findByCodes(Collection<Code> codes) {
        return jpa.findByCodeIn(codes.stream().map(Code::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Map<Code, Long> idsByCode() {
        return jpa.findCodes().stream()
                .collect(Collectors.toMap(point -> new Code(point.getCode()), PointJpaRepository.CodeAndId::getId));
    }

    @Override
    public boolean existsByCode(Code code) {
        return jpa.existsByCode(code.value());
    }

    @Override
    public OperationalPoint save(OperationalPoint point) {
        return store.save(point);
    }

    @Override
    public void saveAll(List<OperationalPoint> points) {
        store.saveAll(points);
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
