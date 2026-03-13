package com.recruitment.system.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ExamAnswerItemSaveRequest {

    @NotNull
    private Long questionId;

    @NotBlank
    @Size(max = 20000)
    private String answerContent;
}
