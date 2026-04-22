package com.johnjob.admin.service;

import com.johnjob.admin.domain.JobDefinitionEntity;
import com.johnjob.admin.domain.JobLogEntity;
import com.johnjob.admin.domain.TriggerRecordEntity;
import com.johnjob.admin.repo.JobLogRepository;
import com.johnjob.admin.repo.TriggerRecordRepository;
import com.johnjob.api.JobLogStatus;
import com.johnjob.api.TriggerRecordStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class TriggerPersistenceService {

    private final TriggerRecordRepository triggerRecordRepository;
    private final JobLogRepository jobLogRepository;

    public TriggerPersistenceService(
            TriggerRecordRepository triggerRecordRepository,
            JobLogRepository jobLogRepository
    ) {
        this.triggerRecordRepository = triggerRecordRepository;
        this.jobLogRepository = jobLogRepository;
    }

    public record TriggerBundle(String triggerId, Long jobLogId) {
    }

    /**
     * 插入 trigger + job_log；若 dedupe 冲突则返回 empty。
     */
    @Transactional
    public java.util.Optional<TriggerBundle> tryCreate(JobDefinitionEntity job, String dedupeKey, Instant fireTime) {
        String triggerId = UUID.randomUUID().toString();
        TriggerRecordEntity tr = new TriggerRecordEntity();
        tr.setTriggerId(triggerId);
        tr.setJobId(job.getId());
        tr.setDedupeKey(dedupeKey);
        tr.setFireTime(fireTime);
        tr.setStatus(TriggerRecordStatus.CREATED);
        tr.setCreatedAt(Instant.now());

        JobLogEntity log = new JobLogEntity();
        log.setTriggerId(triggerId);
        log.setJobId(job.getId());
        log.setStatus(JobLogStatus.PENDING);
        log.setStartedAt(fireTime);

        try {
            triggerRecordRepository.save(tr);
            JobLogEntity saved = jobLogRepository.save(log);
            return java.util.Optional.of(new TriggerBundle(triggerId, saved.getId()));
        } catch (DataIntegrityViolationException ex) {
            return java.util.Optional.empty();
        }
    }
}
