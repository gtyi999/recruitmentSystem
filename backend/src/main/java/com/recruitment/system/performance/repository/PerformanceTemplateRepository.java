package com.recruitment.system.performance.repository;

import com.recruitment.system.performance.entity.PerformanceTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerformanceTemplateRepository extends JpaRepository<PerformanceTemplateEntity, Long> {

    Optional<PerformanceTemplateEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<PerformanceTemplateEntity> findByTenantIdAndDeletedFalseOrderByUpdatedAtDesc(Long tenantId);
}
