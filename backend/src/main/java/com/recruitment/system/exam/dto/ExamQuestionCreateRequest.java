package com.recruitment.system.exam.dto;

import com.recruitment.system.exam.enums.ExamQuestionTypeEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ExamQuestionCreateRequest {

    @NotNull
    private ExamQuestionTypeEnum questionType;

    @NotBlank
    @Size(max = 5000)
    private String questionStem;

    private List<@Size(max = 500) String> options;

    private List<@Size(max = 100) String> correctAnswer;

    @Size(max = 5000)
    private String referenceAnswer;

    private List<@Size(max = 200) String> knowledgePoints;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal questionScore;
}
