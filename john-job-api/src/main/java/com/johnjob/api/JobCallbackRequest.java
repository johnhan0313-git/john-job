package com.johnjob.api;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record JobCallbackRequest(
        String triggerId,
        String runToken,
        boolean success,
        String message,
        String payload
) {
}
