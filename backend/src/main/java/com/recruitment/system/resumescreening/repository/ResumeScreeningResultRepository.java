package com.recruitment.system.resumescreening.repository;

import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.enums.ResumeScreeningResultStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeScreeningResultRepository extends JpaRepository<ResumeScreeningResultEntity, Long> {

    Optional<ResumeScreeningResultEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Page<ResumeScreeningResultEntity> findByTenantIdAndScreeningTaskIdAndDeletedFalse(Long tenantId, Long taskId, Pageable pageable);

    List<ResumeScreeningResultEntity> findByTenantIdAndScreeningTaskIdAndResultStatusAndDeletedFalse(
        Long tenantId, Long taskId, ResumeScreeningResultStatusEnum resultStatus);

    List<ResumeScreeningResultEntity> findByTenantIdAndScreeningTaskIdAndDeletedFalse(Long tenantId, Long taskId);
}
