package com.recruitment.system.performance.repository;

import com.recruitment.system.performance.entity.PerformanceKpiRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerformanceKpiRecordRepository extends JpaRepository<PerformanceKpiRecordEntity, Long> {

    List<PerformanceKpiRecordEntity> findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long assessmentId);
}
