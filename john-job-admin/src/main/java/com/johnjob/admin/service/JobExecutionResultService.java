package com.johnjob.admin.service;

import com.johnjob.admin.config.JohnJobAdminProperties;
import com.johnjob.admin.domain.JobLogEntity;
import com.johnjob.admin.repo.JobLogRepository;
import com.johnjob.admin.repo.TriggerRecordRepository;
import com.johnjob.api.JobAsyncAcceptResponse;
import com.johnjob.api.JobCallbackRequest;
import com.johnjob.api.JobExecuteResponse;
import com.johnjob.api.JobLogStatus;
import com.johnjob.api.spi.ServiceInstanceLocator;
import com.johnjob.api.TriggerRecordStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Service
public class JobExecutionResultService {

    private final JobLogRepository jobLogRepository;
    private final TriggerRecordRepository triggerRecordRepository;
    private final JohnJobAdminProperties properties;

    public JobExecutionResultService(
            JobLogRepository jobLogRepository,
            TriggerRecordRepository triggerRecordRepository,
            JohnJobAdminProperties properties
    ) {
        this.jobLogRepository = jobLogRepository;
        this.triggerRecordRepository = triggerRecordRepository;
        this.properties = properties;
    }

    @Transactional
    public void finalizeSync(String triggerId, ServiceInstanceLocator.ExecutorEndpoint endpoint, JobExecuteResponse response) {
        JobLogEntity log = jobLogRepository.findByTriggerId(triggerId).orElseThrow();
        log.setExecutorInstance(endpoint.instanceId());
        log.setFinishedAt(Instant.now());
        if (response != null && response.success()) {
            log.setStatus(JobLogStatus.SUCCESS);
        } else {
            log.setStatus(JobLogStatus.FAILED);
        }
        if (response != null) {
            log.setMessage(response.message());
            log.setResultPayload(response.payload());
        } else {
            log.setMessage("Empty response");
        }
        jobLogRepository.save(log);
        triggerRecordRepository.findById(triggerId).ifPresent(tr -> {
            tr.setStatus(TriggerRecordStatus.COMPLETED);
            triggerRecordRepository.save(tr);
        });
    }

    @Transactional
    public void markAsyncAccepted(
            String triggerId,
            ServiceInstanceLocator.ExecutorEndpoint endpoint,
            JobAsyncAcceptResponse accept
    ) {
        JobLogEntity log = jobLogRepository.findByTriggerId(triggerId).orElseThrow();
        log.setExecutorInstance(endpoint.instanceId());
        log.setStatus(JobLogStatus.RUNNING);
        log.setRunToken(accept.runToken());
        log.setDeadlineAt(Instant.now().plus(properties.getAdmin().getAsyncDeadline()));
        jobLogRepository.save(log);
        triggerRecordRepository.findById(triggerId).ifPresent(tr -> {
            tr.setStatus(TriggerRecordStatus.DISPATCHED);
            triggerRecordRepository.save(tr);
        });
    }

    @Transactional
    public void failJobLog(String triggerId, String message) {
        jobLogRepository.findByTriggerId(triggerId).ifPresent(log -> {
            log.setStatus(JobLogStatus.FAILED);
            log.setMessage(message);
            log.setFinishedAt(Instant.now());
            jobLogRepository.save(log);
        });
        triggerRecordRepository.findById(triggerId).ifPresent(tr -> {
            tr.setStatus(TriggerRecordStatus.FAILED);
            triggerRecordRepository.save(tr);
        });
    }

    @Transactional
    public void completeAsyncCallback(JobCallbackRequest req) {
        JobLogEntity log = jobLogRepository.findByTriggerId(req.triggerId()).orElseThrow();
        if (log.getStatus() == JobLogStatus.SUCCESS || log.getStatus() == JobLogStatus.FAILED) {
            return;
        }
        if (log.getStatus() != JobLogStatus.RUNNING) {
            return;
        }
        if (!Objects.equals(log.getRunToken(), req.runToken())) {
            throw new SecurityException("Invalid run token");
        }
        log.setStatus(req.success() ? JobLogStatus.SUCCESS : JobLogStatus.FAILED);
        log.setMessage(req.message());
        log.setResultPayload(req.payload());
        log.setFinishedAt(Instant.now());
        jobLogRepository.save(log);
        triggerRecordRepository.findById(req.triggerId()).ifPresent(tr -> {
            tr.setStatus(TriggerRecordStatus.COMPLETED);
            triggerRecordRepository.save(tr);
        });
    }

    @Transactional
    public void markTimeout(String triggerId) {
        jobLogRepository.findByTriggerId(triggerId).ifPresent(log -> {
            if (log.getStatus() != JobLogStatus.RUNNING) {
                return;
            }
            log.setStatus(JobLogStatus.TIMEOUT);
            log.setMessage("Async execution timed out");
            log.setFinishedAt(Instant.now());
            jobLogRepository.save(log);
        });
        triggerRecordRepository.findById(triggerId).ifPresent(tr -> {
            tr.setStatus(TriggerRecordStatus.FAILED);
            triggerRecordRepository.save(tr);
        });
    }
}
