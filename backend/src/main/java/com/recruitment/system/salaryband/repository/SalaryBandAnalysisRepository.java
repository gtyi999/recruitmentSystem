package com.recruitment.system.salaryband.repository;

import com.recruitment.system.salaryband.entity.SalaryBandAnalysisEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAnalysisStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SalaryBandAnalysisRepository extends JpaRepository<SalaryBandAnalysisEntity, Long> {

    Optional<SalaryBandAnalysisEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Page<SalaryBandAnalysisEntity> findByTenantIdAndDeletedFalse(Long tenantId, Pageable pageable);

    Page<SalaryBandAnalysisEntity> findByTenantIdAndJobIdAndDeletedFalse(Long tenantId, Long jobId, Pageable pageable);

    Page<SalaryBandAnalysisEntity> findByTenantIdAndCandidateIdAndDeletedFalse(Long tenantId, Long candidateId, Pageable pageable);

    @Query("""
        select a from SalaryBandAnalysisEntity a
        where a.tenantId = :tenantId
          and a.deleted = false
          and (:jobId is null or a.jobId = :jobId)
          and (:candidateId is null or a.candidateId = :candidateId)
          and (:status is null or a.analysisStatus = :status)
        """)
    Page<SalaryBandAnalysisEntity> pageQuery(@Param("tenantId") Long tenantId,
                                             @Param("jobId") Long jobId,
                                             @Param("candidateId") Long candidateId,
                                             @Param("status") SalaryBandAnalysisStatusEnum status,
                                             Pageable pageable);
}
