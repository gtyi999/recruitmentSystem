package com.recruitment.system.performance.repository;

import com.recruitment.system.performance.entity.PerformanceAttendanceLinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerformanceAttendanceLinkRepository extends JpaRepository<PerformanceAttendanceLinkEntity, Long> {

    List<PerformanceAttendanceLinkEntity> findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long assessmentId);
}
