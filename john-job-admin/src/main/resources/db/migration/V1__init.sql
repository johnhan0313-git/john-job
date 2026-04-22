CREATE TABLE job_definition (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    handler_name VARCHAR(128) NOT NULL,
    executor_service_id VARCHAR(128) NOT NULL,
    cron_expr VARCHAR(128) NULL,
    invocation_mode VARCHAR(16) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    job_params TEXT NULL,
    zone_id VARCHAR(64) NULL,
    next_fire_time TIMESTAMP(3) NULL,
    created_at TIMESTAMP(3) NOT NULL,
    updated_at TIMESTAMP(3) NOT NULL,
    CONSTRAINT uk_job_name UNIQUE (name)
);

CREATE INDEX idx_job_next_fire ON job_definition (enabled, next_fire_time);

CREATE TABLE trigger_record (
    trigger_id VARCHAR(64) NOT NULL PRIMARY KEY,
    job_id BIGINT NOT NULL,
    dedupe_key VARCHAR(128) NOT NULL,
    fire_time TIMESTAMP(3) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP(3) NOT NULL,
    CONSTRAINT uk_job_dedupe UNIQUE (job_id, dedupe_key)
);

CREATE TABLE job_log (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    trigger_id VARCHAR(64) NOT NULL,
    job_id BIGINT NOT NULL,
    executor_instance VARCHAR(256) NULL,
    status VARCHAR(32) NOT NULL,
    message TEXT NULL,
    result_payload TEXT NULL,
    run_token VARCHAR(64) NULL,
    deadline_at TIMESTAMP(3) NULL,
    started_at TIMESTAMP(3) NOT NULL,
    finished_at TIMESTAMP(3) NULL,
    CONSTRAINT uk_job_log_trigger UNIQUE (trigger_id)
);

CREATE INDEX idx_job_log_job ON job_log (job_id);

CREATE TABLE shedlock (
    name VARCHAR(64) NOT NULL,
    lock_until TIMESTAMP(3) NOT NULL,
    locked_at TIMESTAMP(3) NOT NULL,
    locked_by VARCHAR(255) NOT NULL,
    PRIMARY KEY (name)
);
