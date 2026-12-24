package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.domain.Driver;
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
class DriverPersistenceAdapter implements DriverRepository {

    private final DriverJpaRepository jpa;
    private final DriverEntityMapper mapper;
    private final EntityStore<Driver, DriverEntity> store;

    DriverPersistenceAdapter(DriverJpaRepository jpa, DriverEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, DriverEntity::new, Driver::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public PageResult<Driver> find(
            String text, Long vehicleId, Long basePointId, Boolean active, PageQuery page) {
        Specification<DriverEntity> filter = Queries.<DriverEntity>contains(text, "code", "name")
                .and(Queries.has("vehicleIds", vehicleId))
                .and(Queries.equal("basePointId", basePointId))
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "code")), mapper::toDomain);
    }

    @Override
    public Optional<Driver> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Driver> findByIdToChange(long id) {
        return jpa.lockById(id).map(mapper::toDomain);
    }

    @Override
    public List<Driver> findByCodes(Collection<Code> codes) {
        return toDomain(jpa.findByCodeIn(codes.stream().map(Code::value).toList()));
    }

    @Override
    public List<Driver> findByVehicleIds(Collection<Long> vehicleIds) {
        return toDomain(jpa.findByVehicleIds(vehicleIds));
    }

    @Override
    public boolean existsByCode(Code code) {
        return jpa.existsByCode(code.value());
    }

    @Override
    public Driver save(Driver driver) {
        return store.save(driver);
    }

    @Override
    public void saveAll(List<Driver> drivers) {
        store.saveAll(drivers);
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    private List<Driver> toDomain(List<DriverEntity> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }
}
