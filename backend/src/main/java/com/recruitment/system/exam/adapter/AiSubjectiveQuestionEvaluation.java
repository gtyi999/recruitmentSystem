package com.recruitment.system.exam.adapter;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AiSubjectiveQuestionEvaluation {

    private Long questionId;
    private BigDecimal score;
    private String comment;
    private List<String> weakPoints;
}
