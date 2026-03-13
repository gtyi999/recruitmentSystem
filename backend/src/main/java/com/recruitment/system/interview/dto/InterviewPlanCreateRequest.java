package com.recruitment.system.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewPlanCreateRequest {

    @NotNull
    private Long jobId;

    @NotNull
    private Long candidateId;

    private Long talentProfileVersionId;

    @Size(max = 128)
    private String planName;

    private LocalDateTime scheduledStartAt;

    private LocalDateTime scheduledEndAt;

    @Size(max = 64)
    private String interviewer;

    @Size(max = 32)
    private String interviewMode;

    @Size(max = 500)
    private String remark;
}
