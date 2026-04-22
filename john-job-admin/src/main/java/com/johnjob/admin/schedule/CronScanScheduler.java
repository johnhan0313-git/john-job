package com.johnjob.admin.schedule;

import com.johnjob.admin.domain.JobDefinitionEntity;
import com.johnjob.admin.repo.JobDefinitionRepository;
import com.johnjob.admin.service.JobDispatchService;
import com.johnjob.admin.support.CronNextFire;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class CronScanScheduler {

    private final JobDefinitionRepository jobDefinitionRepository;
    private final JobDispatchService jobDispatchService;

    public CronScanScheduler(JobDefinitionRepository jobDefinitionRepository, JobDispatchService jobDispatchService) {
        this.jobDefinitionRepository = jobDefinitionRepository;
        this.jobDispatchService = jobDispatchService;
    }

    @Scheduled(fixedDelayString = "${john.job.admin.cron-scan-interval-ms:10000}")
    @SchedulerLock(name = "john-job-cron-scan", lockAtMostFor = "PT9S", lockAtLeastFor = "PT1S")
    public void scan() {
        Instant now = Instant.now();
        List<JobDefinitionEntity> due = jobDefinitionRepository.findDueCronJobs(now);
        for (JobDefinitionEntity job : due) {
            Instant slot = job.getNextFireTime();
            if (slot == null) {
                continue;
            }
            Instant following = CronNextFire.nextAfterSlot(job, slot);
            int updated = jobDefinitionRepository.claimAdvanceNextFire(job.getId(), slot, following, Instant.now());
            if (updated != 1) {
                continue;
            }
            JobDefinitionEntity fresh = jobDefinitionRepository.findById(job.getId()).orElseThrow();
            jobDispatchService.dispatchAfterCronClaim(fresh, slot);
        }
    }
}
