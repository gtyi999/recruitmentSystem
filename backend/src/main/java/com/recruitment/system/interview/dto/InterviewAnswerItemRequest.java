package com.recruitment.system.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewAnswerItemRequest {

    @NotNull
    private Long questionId;

    @NotBlank
    @Size(max = 10000)
    private String candidateAnswer;

    @Size(max = 2000)
    private String interviewerNote;

    private LocalDateTime answeredAt;
}
