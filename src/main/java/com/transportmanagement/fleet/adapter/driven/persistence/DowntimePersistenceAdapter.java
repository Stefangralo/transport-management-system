package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.application.port.driven.DowntimeRepository;
import com.transportmanagement.fleet.domain.VehicleDowntime;
import com.transportmanagement.shared.adapter.driven.persistence.EntityStore;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
class DowntimePersistenceAdapter implements DowntimeRepository {

    private final DowntimeJpaRepository jpa;
    private final DowntimeEntityMapper mapper;
    private final EntityStore<VehicleDowntime, DowntimeEntity> store;

    DowntimePersistenceAdapter(DowntimeJpaRepository jpa, DowntimeEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, DowntimeEntity::new, VehicleDowntime::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public List<VehicleDowntime> findByVehicle(long vehicleId) {
        return jpa.findByVehicleIdOrderByStartsAt(vehicleId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public VehicleDowntime save(VehicleDowntime downtime) {
        return store.save(downtime);
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    @Override
    public void deleteByVehicle(long vehicleId) {
        jpa.deleteByVehicleId(vehicleId);
    }
}
