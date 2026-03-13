package com.recruitment.system.interview.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InterviewPlanVO {

    private Long id;
    private String planName;
    private Long jobId;
    private Long candidateId;
    private String candidateName;
    private Long talentProfileVersionId;
    private Long resumeParseResultId;
    private String planStatus;
    private LocalDateTime scheduledStartAt;
    private LocalDateTime scheduledEndAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private BigDecimal finalScore;
    private String finalComment;
    private List<String> finalStrengths;
    private List<String> finalRiskPoints;
    private String finalRecommendation;
    private Boolean manualAdjusted;
    private String adjustedBy;
    private LocalDateTime adjustedAt;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
