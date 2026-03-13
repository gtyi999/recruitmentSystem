package com.recruitment.system.resumescreening.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResumeScreeningResultVO {

    private Long id;
    private Long screeningTaskId;
    private Long candidateId;
    private String candidateName;
    private Long resumeAttachmentId;
    private Long resumeParseResultId;
    private String resultStatus;
    private BigDecimal matchScore;
    private String matchLevel;
    private List<String> matchedItems;
    private List<String> unmatchedItems;
    private List<String> riskTips;
    private String recommendationReason;
    private Boolean suggestNextRound;
    private String hrMarkStatus;
    private String hrRemark;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime completedAt;
}
