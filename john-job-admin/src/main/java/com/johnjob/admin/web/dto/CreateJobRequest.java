package com.johnjob.admin.web.dto;

import com.johnjob.api.JobInvocationMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateJobRequest(
        @NotBlank String name,
        @NotBlank String handlerName,
        @NotBlank String executorServiceId,
        String cronExpr,
        JobInvocationMode invocationMode,
        Boolean enabled,
        String jobParams,
        String zoneId
) {
}
