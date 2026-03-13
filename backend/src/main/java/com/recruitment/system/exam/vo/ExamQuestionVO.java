package com.recruitment.system.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamQuestionVO {

    private Long id;
    private Long paperId;
    private Integer questionNo;
    private String questionType;
    private String questionStem;
    private List<String> options;
    private List<String> correctAnswer;
    private String referenceAnswer;
    private List<String> knowledgePoints;
    private BigDecimal questionScore;
    private String sourceType;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
