package com.recruitment.system.exam.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.exam.enums.ExamPaperStatusEnum;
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
@Table(name = "ai_exam_paper")
public class ExamPaperEntity extends BaseTenantAuditEntity {

    @Column(name = "paper_name", nullable = false, length = 128)
    private String paperName;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "talent_profile_version_id", nullable = false)
    private Long talentProfileVersionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "paper_status", nullable = false, length = 32)
    private ExamPaperStatusEnum paperStatus;

    @Column(name = "question_count", nullable = false)
    private Integer questionCount;

    @Column(name = "objective_total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal objectiveTotalScore;

    @Column(name = "subjective_total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal subjectiveTotalScore;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "pass_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal passScore;

    @Column(name = "remark", length = 500)
    private String remark;
}
