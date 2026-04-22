package com.johnjob.admin.service;

import com.johnjob.admin.domain.JobDefinitionEntity;
import com.johnjob.admin.repo.JobDefinitionRepository;
import com.johnjob.admin.support.RestExecutorInvoker;
import com.johnjob.admin.support.SpringCloudServiceInstanceLocator;
import com.johnjob.api.JobAsyncAcceptResponse;
import com.johnjob.api.JobExecuteRequest;
import com.johnjob.api.JobExecuteResponse;
import com.johnjob.api.JobInvocationMode;
import com.johnjob.api.spi.ServiceInstanceLocator;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class JobDispatchService {

    private final JobDefinitionRepository jobDefinitionRepository;
    private final TriggerPersistenceService triggerPersistenceService;
    private final SpringCloudServiceInstanceLocator instanceLocator;
    private final RestExecutorInvoker executorInvoker;
    private final JobExecutionResultService jobExecutionResultService;

    public JobDispatchService(
            JobDefinitionRepository jobDefinitionRepository,
            TriggerPersistenceService triggerPersistenceService,
            SpringCloudServiceInstanceLocator instanceLocator,
            RestExecutorInvoker executorInvoker,
            JobExecutionResultService jobExecutionResultService
    ) {
        this.jobDefinitionRepository = jobDefinitionRepository;
        this.triggerPersistenceService = triggerPersistenceService;
        this.instanceLocator = instanceLocator;
        this.executorInvoker = executorInvoker;
        this.jobExecutionResultService = jobExecutionResultService;
    }

    public void triggerManual(long jobId) {
        JobDefinitionEntity job = jobDefinitionRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));
        if (!job.isEnabled()) {
            throw new IllegalStateException("Job disabled: " + jobId);
        }
        Instant fireTime = Instant.now();
        String dedupe = UUID.randomUUID().toString();
        var bundle = triggerPersistenceService.tryCreate(job, dedupe, fireTime)
                .orElseThrow(() -> new IllegalStateException("Duplicate trigger (unexpected for manual)"));
        dispatchHttp(job, bundle.triggerId());
    }

    public void dispatchAfterCronClaim(JobDefinitionEntity job, Instant slot) {
        String dedupe = job.getId() + ":" + slot.toEpochMilli();
        var bundle = triggerPersistenceService.tryCreate(job, dedupe, slot);
        if (bundle.isEmpty()) {
            return;
        }
        dispatchHttp(job, bundle.get().triggerId());
    }

    private void dispatchHttp(JobDefinitionEntity job, String triggerId) {
        JobExecuteRequest request = new JobExecuteRequest(
                triggerId,
                job.getId(),
                job.getHandlerName(),
                job.getInvocationMode(),
                job.getJobParams()
        );

        List<ServiceInstanceLocator.ExecutorEndpoint> endpoints =
                instanceLocator.listInstances(job.getExecutorServiceId());
        if (endpoints.isEmpty()) {
            jobExecutionResultService.failJobLog(triggerId, "No executor instances for service: " + job.getExecutorServiceId());
            return;
        }

        ServiceInstanceLocator.ExecutorEndpoint endpoint = pick(endpoints);

        try {
            if (job.getInvocationMode() == JobInvocationMode.SYNC) {
                JobExecuteResponse response = executorInvoker.invokeSync(endpoint, request);
                jobExecutionResultService.finalizeSync(triggerId, endpoint, response);
            } else {
                JobAsyncAcceptResponse accept = executorInvoker.invokeAsyncAccepted(endpoint, request);
                jobExecutionResultService.markAsyncAccepted(triggerId, endpoint, accept);
            }
        } catch (RuntimeException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            jobExecutionResultService.failJobLog(triggerId, msg);
        }
    }

    private static ServiceInstanceLocator.ExecutorEndpoint pick(List<ServiceInstanceLocator.ExecutorEndpoint> endpoints) {
        int i = ThreadLocalRandom.current().nextInt(endpoints.size());
        return endpoints.get(i);
    }
}
