package com.johnjob.api;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record JobExecuteRequest(
        String triggerId,
        Long jobId,
        String handlerName,
        JobInvocationMode invocationMode,
        String paramsJson
) {
}
