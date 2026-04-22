package com.johnjob.admin.service;

import com.johnjob.admin.domain.JobDefinitionEntity;
import com.johnjob.admin.repo.JobDefinitionRepository;
import com.johnjob.admin.support.CronNextFire;
import com.johnjob.admin.web.dto.CreateJobRequest;
import com.johnjob.admin.web.dto.JobResponse;
import com.johnjob.api.JobInvocationMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class JobDefinitionService {

    private final JobDefinitionRepository jobDefinitionRepository;

    public JobDefinitionService(JobDefinitionRepository jobDefinitionRepository) {
        this.jobDefinitionRepository = jobDefinitionRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> list() {
        return jobDefinitionRepository.findAll().stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse get(long id) {
        return jobDefinitionRepository.findById(id).map(JobResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + id));
    }

    @Transactional
    public JobResponse create(CreateJobRequest req) {
        jobDefinitionRepository.findByName(req.name()).ifPresent(j -> {
            throw new IllegalStateException("Job name already exists: " + req.name());
        });
        Instant now = Instant.now();
        JobDefinitionEntity e = new JobDefinitionEntity();
        e.setName(req.name());
        e.setHandlerName(req.handlerName());
        e.setExecutorServiceId(req.executorServiceId());
        e.setCronExpr(req.cronExpr());
        e.setInvocationMode(req.invocationMode() != null ? req.invocationMode() : JobInvocationMode.SYNC);
        e.setEnabled(req.enabled() != null ? req.enabled() : Boolean.TRUE);
        e.setJobParams(req.jobParams());
        e.setZoneId(req.zoneId());
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        if (req.cronExpr() != null && !req.cronExpr().isBlank()) {
            e.setNextFireTime(CronNextFire.firstFire(e, now));
        }
        JobDefinitionEntity saved = jobDefinitionRepository.save(e);
        return JobResponse.from(saved);
    }

    @Transactional
    public JobResponse update(long id, CreateJobRequest req) {
        JobDefinitionEntity e = jobDefinitionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + id));
        Instant now = Instant.now();
        e.setHandlerName(req.handlerName());
        e.setExecutorServiceId(req.executorServiceId());
        e.setCronExpr(req.cronExpr());
        if (req.invocationMode() != null) {
            e.setInvocationMode(req.invocationMode());
        }
        if (req.enabled() != null) {
            e.setEnabled(req.enabled());
        }
        e.setJobParams(req.jobParams());
        e.setZoneId(req.zoneId());
        e.setUpdatedAt(now);
        if (req.cronExpr() != null && !req.cronExpr().isBlank()) {
            e.setNextFireTime(CronNextFire.firstFire(e, now));
        } else {
            e.setNextFireTime(null);
        }
        JobDefinitionEntity saved = jobDefinitionRepository.save(e);
        return JobResponse.from(saved);
    }
}
