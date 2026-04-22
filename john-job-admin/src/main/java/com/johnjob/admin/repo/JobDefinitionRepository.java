package com.johnjob.admin.repo;

import com.johnjob.admin.domain.JobDefinitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobDefinitionRepository extends JpaRepository<JobDefinitionEntity, Long> {

    Optional<JobDefinitionEntity> findByName(String name);

    @Query("select j from JobDefinitionEntity j where j.enabled = true and j.cronExpr is not null "
            + "and j.nextFireTime is not null and j.nextFireTime <= :now")
    List<JobDefinitionEntity> findDueCronJobs(@Param("now") Instant now);

    @Modifying
    @Query("update JobDefinitionEntity j set j.nextFireTime = :next, j.updatedAt = :updatedAt "
            + "where j.id = :id and j.nextFireTime = :slot")
    int claimAdvanceNextFire(
            @Param("id") Long id,
            @Param("slot") Instant slot,
            @Param("next") Instant next,
            @Param("updatedAt") Instant updatedAt
    );
}
