package com.transportmanagement.point.adapter.driven.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

interface PointJpaRepository extends JpaRepository<PointEntity, Long>, JpaSpecificationExecutor<PointEntity> {

    interface CodeAndId {

        String getCode();

        Long getId();
    }

    boolean existsByCode(String code);

    List<PointEntity> findByCodeIn(Collection<String> codes);

    @Query("select p.code as code, p.id as id from PointEntity p")
    List<CodeAndId> findCodes();
}
