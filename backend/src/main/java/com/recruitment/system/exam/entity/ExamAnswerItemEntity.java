package com.recruitment.system.exam.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.exam.enums.ExamQuestionTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "ai_exam_answer_item")
public class ExamAnswerItemEntity extends BaseTenantAuditEntity {

    @Column(name = "answer_sheet_id", nullable = false)
    private Long answerSheetId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 32)
    private ExamQuestionTypeEnum questionType;

    @Column(name = "question_stem_snapshot", nullable = false, columnDefinition = "TEXT")
    private String questionStemSnapshot;

    @Column(name = "answer_content", columnDefinition = "LONGTEXT")
    private String answerContent;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "objective_score", precision = 10, scale = 2)
    private BigDecimal objectiveScore;

    @Column(name = "subjective_ai_score", precision = 10, scale = 2)
    private BigDecimal subjectiveAiScore;

    @Column(name = "subjective_ai_comment", columnDefinition = "TEXT")
    private String subjectiveAiComment;

    @Column(name = "final_score", precision = 10, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "manual_score", precision = 10, scale = 2)
    private BigDecimal manualScore;

    @Column(name = "manual_comment", columnDefinition = "TEXT")
    private String manualComment;

    @Column(name = "reviewed", nullable = false)
    private Boolean reviewed;
}
