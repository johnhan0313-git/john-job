package com.johnjob.admin.support;

import com.johnjob.admin.domain.JobDefinitionEntity;
import org.springframework.scheduling.support.CronExpression;

import java.time.Instant;

public final class CronNextFire {

    private CronNextFire() {
    }

    /**
     * 当前槽位触发完成后，计算下一次触发时间（严格晚于 slot）。
     */
    public static Instant nextAfterSlot(JobDefinitionEntity job, Instant slot) {
        CronExpression cron = CronExpression.parse(job.getCronExpr());
        Instant next = cron.next(slot);
        if (next == null) {
            throw new IllegalStateException("No next fire for cron: " + job.getCronExpr());
        }
        return next;
    }

    public static Instant firstFire(JobDefinitionEntity job, Instant from) {
        CronExpression cron = CronExpression.parse(job.getCronExpr());
        Instant next = cron.next(from);
        if (next == null) {
            throw new IllegalStateException("No next fire for cron: " + job.getCronExpr());
        }
        return next;
    }
}
