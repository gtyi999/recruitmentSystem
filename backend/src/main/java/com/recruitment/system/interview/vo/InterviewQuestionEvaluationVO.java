package com.recruitment.system.interview.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InterviewQuestionEvaluationVO {

    private Long evaluationId;
    private Long answerId;
    private Long questionId;
    private BigDecimal aiScore;
    private String aiComment;
    private List<String> strengths;
    private List<String> riskPoints;
    private BigDecimal finalScore;
    private String finalComment;
}
