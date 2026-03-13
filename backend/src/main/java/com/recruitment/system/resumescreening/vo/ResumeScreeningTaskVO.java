package com.recruitment.system.resumescreening.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeScreeningTaskVO {

    private Long id;
    private String taskName;
    private Long jobId;
    private Long talentProfileId;
    private Long talentProfileVersionId;
    private String taskStatus;
    private Integer totalCount;
    private Integer successCount;
    private Integer failedCount;
    private Integer progressPercent;
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
}
