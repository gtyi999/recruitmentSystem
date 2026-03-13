package com.recruitment.system.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class InterviewQuestionVO {

    private Long id;
    private Long planId;
    private Integer questionNo;
    private String questionCategory;
    private String questionText;
    private List<String> expectedPoints;
    private String sourceType;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
