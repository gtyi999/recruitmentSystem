package com.recruitment.system.interview.dto;

import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InterviewPlanStatusUpdateRequest {

    @NotNull
    private InterviewPlanStatusEnum targetStatus;
}
