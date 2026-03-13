package com.recruitment.system.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExamPaperVO {

    private Long id;
    private String paperName;
    private Long jobId;
    private Long talentProfileVersionId;
    private String paperStatus;
    private Integer questionCount;
    private BigDecimal objectiveTotalScore;
    private BigDecimal subjectiveTotalScore;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
