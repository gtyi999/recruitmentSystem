package com.recruitment.system.exam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ExamScoreReviewRequest {

    @Valid
    private List<ExamReviewItemRequest> itemReviews;

    @Size(max = 5000)
    private String reviewComment;

    private Boolean forcePassSuggestion;
}
