package com.recruitment.system.exam.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.exam.enums.ExamAnswerSheetStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_exam_answer_sheet")
public class ExamAnswerSheetEntity extends BaseTenantAuditEntity {

    @Column(name = "paper_id", nullable = false)
    private Long paperId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sheet_status", nullable = false, length = 32)
    private ExamAnswerSheetStatusEnum sheetStatus;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;
}
