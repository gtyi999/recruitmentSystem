package com.recruitment.system.performance.repository;

import com.recruitment.system.performance.entity.PerformanceSupervisorReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerformanceSupervisorReviewRepository extends JpaRepository<PerformanceSupervisorReviewEntity, Long> {

    List<PerformanceSupervisorReviewEntity> findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long assessmentId);
}
