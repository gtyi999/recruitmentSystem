package com.recruitment.system.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewRecordVO {

    private Long id;
    private Long planId;
    private String recordStatus;
    private String interviewer;
    private String interviewMode;
    private String recordSummary;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime updatedAt;
}
