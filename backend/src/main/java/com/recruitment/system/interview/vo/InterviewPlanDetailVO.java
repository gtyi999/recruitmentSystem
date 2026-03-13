package com.recruitment.system.interview.vo;

import lombok.Data;

import java.util.List;

@Data
public class InterviewPlanDetailVO {

    private InterviewPlanVO plan;
    private InterviewRecordVO record;
    private List<InterviewQuestionVO> questions;
    private List<InterviewAnswerVO> answers;
    private InterviewEvaluationVO evaluation;
}
