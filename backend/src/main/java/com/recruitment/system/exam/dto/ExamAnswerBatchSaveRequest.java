package com.recruitment.system.exam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ExamAnswerBatchSaveRequest {

    @NotEmpty
    private List<@Valid ExamAnswerItemSaveRequest> answers;
}
