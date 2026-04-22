package com.johnjob.admin.domain;

import com.johnjob.api.JobLogStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "job_log")
public class JobLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trigger_id", nullable = false, unique = true, length = 64)
    private String triggerId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "executor_instance", length = 256)
    private String executorInstance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private JobLogStatus status;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "result_payload", columnDefinition = "TEXT")
    private String resultPayload;

    @Column(name = "run_token", length = 64)
    private String runToken;

    @Column(name = "deadline_at")
    private Instant deadlineAt;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTriggerId() {
        return triggerId;
    }

    public void setTriggerId(String triggerId) {
        this.triggerId = triggerId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getExecutorInstance() {
        return executorInstance;
    }

    public void setExecutorInstance(String executorInstance) {
        this.executorInstance = executorInstance;
    }

    public JobLogStatus getStatus() {
        return status;
    }

    public void setStatus(JobLogStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getResultPayload() {
        return resultPayload;
    }

    public void setResultPayload(String resultPayload) {
        this.resultPayload = resultPayload;
    }

    public String getRunToken() {
        return runToken;
    }

    public void setRunToken(String runToken) {
        this.runToken = runToken;
    }

    public Instant getDeadlineAt() {
        return deadlineAt;
    }

    public void setDeadlineAt(Instant deadlineAt) {
        this.deadlineAt = deadlineAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
}
