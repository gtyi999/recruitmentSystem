package com.recruitment.system.exam.repository;

import com.recruitment.system.exam.entity.ExamQuestionEntity;
import com.recruitment.system.exam.enums.ExamQuestionSourceEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ExamQuestionRepository extends JpaRepository<ExamQuestionEntity, Long> {

    Optional<ExamQuestionEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<ExamQuestionEntity> findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(Long tenantId, Long paperId, Boolean active);

    List<ExamQuestionEntity> findByTenantIdAndPaperIdAndDeletedFalseOrderByQuestionNoAsc(Long tenantId, Long paperId);

    List<ExamQuestionEntity> findByTenantIdAndPaperIdAndSourceTypeAndDeletedFalse(Long tenantId, Long paperId, ExamQuestionSourceEnum sourceType);

    List<ExamQuestionEntity> findByTenantIdAndPaperIdAndIdInAndDeletedFalse(Long tenantId, Long paperId, Collection<Long> ids);
}
