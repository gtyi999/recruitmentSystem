package com.recruitment.system.interview.repository;

import com.recruitment.system.interview.entity.InterviewQuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestionEntity, Long> {

    Optional<InterviewQuestionEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<InterviewQuestionEntity> findByTenantIdAndPlanIdAndDeletedFalseOrderByQuestionNoAsc(Long tenantId, Long planId);

    List<InterviewQuestionEntity> findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(Long tenantId, Long planId, Boolean active);

    List<InterviewQuestionEntity> findByTenantIdAndPlanIdAndSourceTypeAndDeletedFalse(Long tenantId,
                                                                                       Long planId,
                                                                                       com.recruitment.system.interview.enums.InterviewQuestionSourceEnum sourceType);

    List<InterviewQuestionEntity> findByTenantIdAndPlanIdAndIdInAndDeletedFalse(Long tenantId,
                                                                                 Long planId,
                                                                                 Collection<Long> ids);
}
