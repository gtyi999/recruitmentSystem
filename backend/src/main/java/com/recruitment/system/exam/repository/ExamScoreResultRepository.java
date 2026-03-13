package com.recruitment.system.exam.repository;

import com.recruitment.system.exam.entity.ExamScoreResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamScoreResultRepository extends JpaRepository<ExamScoreResultEntity, Long> {

    Optional<ExamScoreResultEntity> findByTenantIdAndAnswerSheetIdAndDeletedFalse(Long tenantId, Long answerSheetId);
}
