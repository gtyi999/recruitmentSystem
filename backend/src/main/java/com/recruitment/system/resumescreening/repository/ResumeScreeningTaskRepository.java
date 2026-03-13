package com.recruitment.system.resumescreening.repository;

import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeScreeningTaskRepository extends JpaRepository<ResumeScreeningTaskEntity, Long> {

    Optional<ResumeScreeningTaskEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<ResumeScreeningTaskEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);
}
