package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.application.port.driven.AbsenceRepository;
import com.transportmanagement.fleet.domain.DriverAbsence;
import com.transportmanagement.shared.adapter.driven.persistence.EntityStore;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
class AbsencePersistenceAdapter implements AbsenceRepository {

    private final AbsenceJpaRepository jpa;
    private final AbsenceEntityMapper mapper;
    private final EntityStore<DriverAbsence, AbsenceEntity> store;

    AbsencePersistenceAdapter(AbsenceJpaRepository jpa, AbsenceEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, AbsenceEntity::new, DriverAbsence::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public List<DriverAbsence> findByDriver(long driverId) {
        return jpa.findByDriverIdOrderByFrom(driverId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public DriverAbsence save(DriverAbsence absence) {
        return store.save(absence);
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    @Override
    public void deleteByDriver(long driverId) {
        jpa.deleteByDriverId(driverId);
    }
}
