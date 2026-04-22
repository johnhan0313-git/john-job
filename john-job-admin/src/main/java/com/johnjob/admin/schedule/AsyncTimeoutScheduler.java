package com.johnjob.admin.schedule;

import com.johnjob.admin.domain.JobLogEntity;
import com.johnjob.admin.repo.JobLogRepository;
import com.johnjob.admin.service.JobExecutionResultService;
import com.johnjob.api.JobLogStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class AsyncTimeoutScheduler {

    private final JobLogRepository jobLogRepository;
    private final JobExecutionResultService jobExecutionResultService;

    public AsyncTimeoutScheduler(JobLogRepository jobLogRepository, JobExecutionResultService jobExecutionResultService) {
        this.jobLogRepository = jobLogRepository;
        this.jobExecutionResultService = jobExecutionResultService;
    }

    @Scheduled(fixedRate = 60_000)
    public void scanTimeouts() {
        Instant now = Instant.now();
        List<JobLogEntity> timedOut = jobLogRepository.findAsyncTimedOut(JobLogStatus.RUNNING, now);
        for (JobLogEntity log : timedOut) {
            jobExecutionResultService.markTimeout(log.getTriggerId());
        }
    }
}
