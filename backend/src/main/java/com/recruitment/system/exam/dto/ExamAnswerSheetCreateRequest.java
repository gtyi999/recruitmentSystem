package com.recruitment.system.exam.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamAnswerSheetCreateRequest {

    @NotNull
    private Long candidateId;
}
