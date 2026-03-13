package com.recruitment.system.salaryband.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SalaryBandAnalysisListItemVO {

    private Long id;
    private Long jobId;
    private Long candidateId;
    private String analysisStatus;
    private String regionCode;
    private String industryCode;
    private String offerRangeSuggestion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
