package com.johnjob.admin.web.dto;

import com.johnjob.admin.domain.JobDefinitionEntity;
import com.johnjob.api.JobInvocationMode;

import java.time.Instant;

public record JobResponse(
        Long id,
        String name,
        String handlerName,
        String executorServiceId,
        String cronExpr,
        JobInvocationMode invocationMode,
        boolean enabled,
        String jobParams,
        String zoneId,
        Instant nextFireTime,
        Instant createdAt,
        Instant updatedAt
) {
    public static JobResponse from(JobDefinitionEntity e) {
        return new JobResponse(
                e.getId(),
                e.getName(),
                e.getHandlerName(),
                e.getExecutorServiceId(),
                e.getCronExpr(),
                e.getInvocationMode(),
                e.isEnabled(),
                e.getJobParams(),
                e.getZoneId(),
                e.getNextFireTime(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
