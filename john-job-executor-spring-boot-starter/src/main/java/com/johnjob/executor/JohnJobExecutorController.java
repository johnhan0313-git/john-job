package com.johnjob.executor;

import com.johnjob.api.ApiConstants;
import com.johnjob.api.JobAsyncAcceptResponse;
import com.johnjob.api.JobExecuteRequest;
import com.johnjob.api.JobExecuteResponse;
import com.johnjob.api.JobInvocationMode;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class JohnJobExecutorController {

    private final JobHandlerRegistry registry;
    private final AsyncTaskExecutor johnJobTaskExecutor;
    private final JobCallbackClient callbackClient;
    private final JohnJobExecutorProperties executorProperties;

    public JohnJobExecutorController(
            JobHandlerRegistry registry,
            AsyncTaskExecutor johnJobTaskExecutor,
            JobCallbackClient callbackClient,
            JohnJobExecutorProperties executorProperties
    ) {
        this.registry = registry;
        this.johnJobTaskExecutor = johnJobTaskExecutor;
        this.callbackClient = callbackClient;
        this.executorProperties = executorProperties;
    }

    @PostMapping(value = ApiConstants.EXECUTOR_EXECUTE_PATH, consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> execute(@RequestBody JobExecuteRequest request) {
        JobHandler handler = registry.get(request.handlerName())
                .orElseThrow(() -> new IllegalArgumentException("Unknown handler: " + request.handlerName()));

        if (request.invocationMode() == JobInvocationMode.SYNC) {
            JobExecuteResponse response = handler.execute(request);
            return ResponseEntity.ok(response);
        }

        if (!StringUtils.hasText(executorProperties.getAdminBaseUrl())) {
            throw new IllegalStateException("john.job.executor.admin-base-url must be set for ASYNC invocation");
        }

        String runToken = UUID.randomUUID().toString();
        String executionId = UUID.randomUUID().toString();

        johnJobTaskExecutor.execute(() -> {
            JobExecuteResponse response = handler.execute(request);
            callbackClient.report(request.triggerId(), runToken, response);
        });

        return ResponseEntity.accepted().body(new JobAsyncAcceptResponse(executionId, runToken));
    }
}
