package com.johnjob.admin.repo;

import com.johnjob.admin.domain.TriggerRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TriggerRecordRepository extends JpaRepository<TriggerRecordEntity, String> {
}
