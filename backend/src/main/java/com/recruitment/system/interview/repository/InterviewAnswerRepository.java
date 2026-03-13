package com.recruitment.system.interview.repository;

import com.recruitment.system.interview.entity.InterviewAnswerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswerEntity, Long> {

    List<InterviewAnswerEntity> findByTenantIdAndPlanIdAndDeletedFalseOrderByAnsweredAtAsc(Long tenantId, Long planId);

    Optional<InterviewAnswerEntity> findByTenantIdAndPlanIdAndQuestionIdAndDeletedFalse(Long tenantId, Long planId, Long questionId);

    List<InterviewAnswerEntity> findByTenantIdAndPlanIdAndDeletedFalse(Long tenantId, Long planId);
}
