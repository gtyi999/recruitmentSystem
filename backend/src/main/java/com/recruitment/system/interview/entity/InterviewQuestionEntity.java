package com.recruitment.system.interview.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.interview.enums.InterviewQuestionCategoryEnum;
import com.recruitment.system.interview.enums.InterviewQuestionSourceEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ai_interview_question")
public class InterviewQuestionEntity extends BaseTenantAuditEntity {

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "question_no", nullable = false)
    private Integer questionNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_category", nullable = false, length = 32)
    private InterviewQuestionCategoryEnum questionCategory;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "expected_points", columnDefinition = "json")
    private String expectedPoints;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 16)
    private InterviewQuestionSourceEnum sourceType;

    @Column(name = "active", nullable = false)
    private Boolean active;
}
