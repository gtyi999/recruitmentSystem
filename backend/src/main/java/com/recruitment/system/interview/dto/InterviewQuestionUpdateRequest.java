package com.recruitment.system.interview.dto;

import com.recruitment.system.interview.enums.InterviewQuestionCategoryEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class InterviewQuestionUpdateRequest {

    @NotNull
    private InterviewQuestionCategoryEnum questionCategory;

    @NotBlank
    @Size(max = 3000)
    private String questionText;

    @Size(max = 20)
    private List<@Size(max = 200) String> expectedPoints;
}
