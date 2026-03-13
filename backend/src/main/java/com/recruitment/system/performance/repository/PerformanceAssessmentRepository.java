package com.recruitment.system.performance.repository;

import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerformanceAssessmentRepository extends JpaRepository<PerformanceAssessmentEntity, Long> {

    Optional<PerformanceAssessmentEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<PerformanceAssessmentEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);
}
