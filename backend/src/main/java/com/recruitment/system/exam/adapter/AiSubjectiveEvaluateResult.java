package com.recruitment.system.exam.adapter;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiSubjectiveEvaluateResult {

    private List<AiSubjectiveQuestionEvaluation> subjectiveEvaluations;
    private String overallComment;
    private String recommendation;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
