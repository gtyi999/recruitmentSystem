package com.recruitment.system.interview.dto;

import com.recruitment.system.interview.enums.InterviewRecordStatusEnum;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewRecordUpdateRequest {

    private InterviewRecordStatusEnum recordStatus;

    @Size(max = 64)
    private String interviewer;

    @Size(max = 32)
    private String interviewMode;

    @Size(max = 5000)
    private String recordSummary;

    private LocalDateTime startedAt;

    private LocalDateTime endedAt;
}
