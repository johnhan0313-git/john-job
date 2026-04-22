package com.johnjob.admin.domain;

import com.johnjob.api.TriggerRecordStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "trigger_record", uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "dedupe_key"}))
public class TriggerRecordEntity {

    @Id
    @Column(name = "trigger_id", length = 64)
    private String triggerId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "dedupe_key", nullable = false, length = 128)
    private String dedupeKey;

    @Column(name = "fire_time", nullable = false)
    private Instant fireTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TriggerRecordStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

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

    public String getDedupeKey() {
        return dedupeKey;
    }

    public void setDedupeKey(String dedupeKey) {
        this.dedupeKey = dedupeKey;
    }

    public Instant getFireTime() {
        return fireTime;
    }

    public void setFireTime(Instant fireTime) {
        this.fireTime = fireTime;
    }

    public TriggerRecordStatus getStatus() {
        return status;
    }

    public void setStatus(TriggerRecordStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
