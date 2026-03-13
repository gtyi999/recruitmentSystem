package com.recruitment.system.interview.vo;

import lombok.Data;

import java.util.List;

@Data
public class InterviewEvaluationVO {

    private Long planId;
    private List<InterviewQuestionEvaluationVO> questionEvaluations;
    private InterviewOverallEvaluationVO overall;
}
