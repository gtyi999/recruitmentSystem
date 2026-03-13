package com.recruitment.system.interview.repository;

import com.recruitment.system.interview.entity.InterviewPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InterviewPlanRepository extends JpaRepository<InterviewPlanEntity, Long> {

    Optional<InterviewPlanEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<InterviewPlanEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);

    List<InterviewPlanEntity> findByTenantIdAndIdInAndDeletedFalse(Long tenantId, Collection<Long> ids);
}
