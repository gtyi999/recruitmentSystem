package com.recruitment.system.interview.adapter;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AiInterviewEvaluationItem {

    private Long questionId;
    private BigDecimal score;
    private String comment;
    private List<String> strengths;
    private List<String> riskPoints;
}
