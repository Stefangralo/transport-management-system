package com.transportmanagement.fleet.adapter.driven.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface AbsenceJpaRepository extends JpaRepository<AbsenceEntity, Long> {

    List<AbsenceEntity> findByDriverIdOrderByFrom(long driverId);

    void deleteByDriverId(long driverId);
}
