package com.johnjob.admin.domain;

import com.johnjob.api.JobInvocationMode;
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
@Table(name = "job_definition")
public class JobDefinitionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 128)
    private String name;

    @Column(name = "handler_name", nullable = false, length = 128)
    private String handlerName;

    @Column(name = "executor_service_id", nullable = false, length = 128)
    private String executorServiceId;

    @Column(name = "cron_expr", length = 128)
    private String cronExpr;

    @Enumerated(EnumType.STRING)
    @Column(name = "invocation_mode", nullable = false, length = 16)
    private JobInvocationMode invocationMode = JobInvocationMode.SYNC;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "job_params", columnDefinition = "TEXT")
    private String jobParams;

    @Column(name = "zone_id", length = 64)
    private String zoneId;

    @Column(name = "next_fire_time")
    private Instant nextFireTime;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public String getExecutorServiceId() {
        return executorServiceId;
    }

    public void setExecutorServiceId(String executorServiceId) {
        this.executorServiceId = executorServiceId;
    }

    public String getCronExpr() {
        return cronExpr;
    }

    public void setCronExpr(String cronExpr) {
        this.cronExpr = cronExpr;
    }

    public JobInvocationMode getInvocationMode() {
        return invocationMode;
    }

    public void setInvocationMode(JobInvocationMode invocationMode) {
        this.invocationMode = invocationMode;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getJobParams() {
        return jobParams;
    }

    public void setJobParams(String jobParams) {
        this.jobParams = jobParams;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public Instant getNextFireTime() {
        return nextFireTime;
    }

    public void setNextFireTime(Instant nextFireTime) {
        this.nextFireTime = nextFireTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
