package com.transportmanagement.fleet.adapter.driven.persistence;

import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.domain.Plate;
import com.transportmanagement.fleet.domain.Vehicle;
import com.transportmanagement.fleet.domain.VehicleType;
import com.transportmanagement.shared.adapter.driven.persistence.EntityStore;
import com.transportmanagement.shared.adapter.driven.persistence.Queries;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
class VehiclePersistenceAdapter implements VehicleRepository {

    private final VehicleJpaRepository jpa;
    private final VehicleEntityMapper mapper;
    private final EntityStore<Vehicle, VehicleEntity> store;

    VehiclePersistenceAdapter(VehicleJpaRepository jpa, VehicleEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
        this.store = new EntityStore<>(jpa, VehicleEntity::new, Vehicle::id, mapper::copy, mapper::toDomain);
    }

    @Override
    public PageResult<Vehicle> find(
            String plate, VehicleType type, Long basePointId, Boolean active, PageQuery page) {
        Specification<VehicleEntity> filter = Queries.<VehicleEntity>contains(plate, "plate")
                .and(Queries.equal("type", type))
                .and(Queries.equal("basePointId", basePointId))
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "plate")), mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findByIdToChange(long id) {
        return jpa.lockById(id).map(mapper::toDomain);
    }

    @Override
    public List<Vehicle> findByPlatesToChange(Collection<Plate> plates) {
        return toDomain(jpa.lockByPlates(plates.stream().map(Plate::value).toList()));
    }

    @Override
    public List<Vehicle> findByIdsUnchanged(Collection<Long> ids) {
        return toDomain(jpa.shareByIds(ids));
    }

    @Override
    public Map<Plate, Long> idsByPlate() {
        return jpa.findPlates().stream().collect(Collectors.toMap(
                vehicle -> new Plate(vehicle.getPlate()), VehicleJpaRepository.PlateAndId::getId));
    }

    @Override
    public boolean existsByPlate(Plate plate) {
        return jpa.existsByPlate(plate.value());
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        return store.save(vehicle);
    }

    @Override
    public void saveAll(List<Vehicle> vehicles) {
        store.saveAll(vehicles);
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    private List<Vehicle> toDomain(List<VehicleEntity> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }
}
