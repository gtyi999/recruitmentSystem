package com.recruitment.system.exam.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.exam.enums.ExamQuestionSourceEnum;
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
@Table(name = "ai_exam_question")
public class ExamQuestionEntity extends BaseTenantAuditEntity {

    @Column(name = "paper_id", nullable = false)
    private Long paperId;

    @Column(name = "question_no", nullable = false)
    private Integer questionNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 32)
    private ExamQuestionTypeEnum questionType;

    @Column(name = "question_stem", nullable = false, columnDefinition = "TEXT")
    private String questionStem;

    @Column(name = "option_json", columnDefinition = "json")
    private String optionJson;

    @Column(name = "correct_answer", columnDefinition = "json")
    private String correctAnswer;

    @Column(name = "reference_answer", columnDefinition = "TEXT")
    private String referenceAnswer;

    @Column(name = "knowledge_points", columnDefinition = "json")
    private String knowledgePoints;

    @Column(name = "question_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal questionScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 16)
    private ExamQuestionSourceEnum sourceType;

    @Column(name = "active", nullable = false)
    private Boolean active;
}
