package com.transportmanagement.fleet.adapter.driven.persistence;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface DriverJpaRepository extends JpaRepository<DriverEntity, Long>, JpaSpecificationExecutor<DriverEntity> {

    boolean existsByCode(String code);

    List<DriverEntity> findByCodeIn(Collection<String> codes);

    @Query("select distinct d from DriverEntity d join d.vehicleIds v where v in :vehicleIds order by d.code")
    List<DriverEntity> findByVehicleIds(Collection<Long> vehicleIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DriverEntity d where d.id = :id")
    Optional<DriverEntity> lockById(long id);
}
