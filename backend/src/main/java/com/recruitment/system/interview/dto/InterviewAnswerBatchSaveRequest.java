package com.recruitment.system.interview.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class InterviewAnswerBatchSaveRequest {

    @NotEmpty
    private List<@Valid InterviewAnswerItemRequest> answers;
}
