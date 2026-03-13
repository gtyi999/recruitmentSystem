package com.recruitment.system.job.repository;

import com.recruitment.system.job.entity.JobRequirementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobRequirementRepository extends JpaRepository<JobRequirementEntity, Long> {

    Optional<JobRequirementEntity> findByJobIdAndTenantIdAndDeletedFalse(Long jobId, Long tenantId);
}
