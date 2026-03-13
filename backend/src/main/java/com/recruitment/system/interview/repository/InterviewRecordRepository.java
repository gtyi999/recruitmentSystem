package com.recruitment.system.interview.repository;

import com.recruitment.system.interview.entity.InterviewRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterviewRecordRepository extends JpaRepository<InterviewRecordEntity, Long> {

    Optional<InterviewRecordEntity> findByTenantIdAndPlanIdAndDeletedFalse(Long tenantId, Long planId);
}
