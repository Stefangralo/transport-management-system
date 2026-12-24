package com.transportmanagement.fleet.adapter.driven.persistence;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** The queries that lock go in order of id, so that two of them never wait for each other. */
interface VehicleJpaRepository extends JpaRepository<VehicleEntity, Long>, JpaSpecificationExecutor<VehicleEntity> {

    interface PlateAndId {

        String getPlate();

        Long getId();
    }

    boolean existsByPlate(String plate);

    @Query("select v.plate as plate, v.id as id from VehicleEntity v")
    List<PlateAndId> findPlates();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VehicleEntity v where v.id = :id")
    Optional<VehicleEntity> lockById(long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VehicleEntity v where v.plate in :plates order by v.id")
    List<VehicleEntity> lockByPlates(Collection<String> plates);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select v from VehicleEntity v where v.id in :ids order by v.id")
    List<VehicleEntity> shareByIds(Collection<Long> ids);
}
