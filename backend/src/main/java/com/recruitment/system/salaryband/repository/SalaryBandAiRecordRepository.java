package com.recruitment.system.salaryband.repository;

import com.recruitment.system.salaryband.entity.SalaryBandAiRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaryBandAiRecordRepository extends JpaRepository<SalaryBandAiRecordEntity, Long> {

    List<SalaryBandAiRecordEntity> findByTenantIdAndAnalysisIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long analysisId);
}
