package com.recruitment.system.exam.repository;

import com.recruitment.system.exam.entity.ExamAnswerSheetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAnswerSheetRepository extends JpaRepository<ExamAnswerSheetEntity, Long> {

    Optional<ExamAnswerSheetEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<ExamAnswerSheetEntity> findByTenantIdAndPaperIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long paperId);
}
