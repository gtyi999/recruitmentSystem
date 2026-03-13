package com.recruitment.system.exam.repository;

import com.recruitment.system.exam.entity.ExamAnswerItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAnswerItemRepository extends JpaRepository<ExamAnswerItemEntity, Long> {

    List<ExamAnswerItemEntity> findByTenantIdAndAnswerSheetIdAndDeletedFalse(Long tenantId, Long answerSheetId);

    Optional<ExamAnswerItemEntity> findByTenantIdAndAnswerSheetIdAndQuestionIdAndDeletedFalse(Long tenantId, Long answerSheetId, Long questionId);
}
