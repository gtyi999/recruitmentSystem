package com.recruitment.system.exam.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExamQuestionScoreVO {

    private Long questionId;
    private String questionType;
    private BigDecimal questionScore;
    private BigDecimal obtainedScore;
    private String comment;
}
