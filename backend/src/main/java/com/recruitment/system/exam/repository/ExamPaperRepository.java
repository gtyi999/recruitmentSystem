package com.recruitment.system.exam.repository;

import com.recruitment.system.exam.entity.ExamPaperEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamPaperRepository extends JpaRepository<ExamPaperEntity, Long> {

    Optional<ExamPaperEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<ExamPaperEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);
}
