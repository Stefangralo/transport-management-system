package com.transportmanagement.fleet.adapter.driven.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface DowntimeJpaRepository extends JpaRepository<DowntimeEntity, Long> {

    List<DowntimeEntity> findByVehicleIdOrderByStartsAt(long vehicleId);

    void deleteByVehicleId(long vehicleId);
}
