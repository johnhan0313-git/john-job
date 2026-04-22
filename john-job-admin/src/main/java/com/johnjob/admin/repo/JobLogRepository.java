package com.johnjob.admin.repo;

import com.johnjob.admin.domain.JobLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import com.johnjob.api.JobLogStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobLogRepository extends JpaRepository<JobLogEntity, Long> {

    Optional<JobLogEntity> findByTriggerId(String triggerId);

    List<JobLogEntity> findByJobIdOrderByStartedAtDesc(Long jobId);

    @Query("select j from JobLogEntity j where j.status = :st and j.deadlineAt is not null and j.deadlineAt < :now")
    List<JobLogEntity> findAsyncTimedOut(@Param("st") JobLogStatus st, @Param("now") Instant now);
}
