package com.recruitment.system.interview.repository;

import com.recruitment.system.interview.entity.InterviewEvaluationEntity;
import com.recruitment.system.interview.enums.InterviewEvaluationScopeEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewEvaluationRepository extends JpaRepository<InterviewEvaluationEntity, Long> {

    List<InterviewEvaluationEntity> findByTenantIdAndPlanIdAndDeletedFalse(Long tenantId, Long planId);

    Optional<InterviewEvaluationEntity> findByTenantIdAndPlanIdAndEvaluationScopeAndDeletedFalse(Long tenantId,
                                                                                                   Long planId,
                                                                                                   InterviewEvaluationScopeEnum evaluationScope);
}
