package com.recruitment.system.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExamAnswerItemVO {

    private Long id;
    private Long answerSheetId;
    private Long questionId;
    private String questionType;
    private String questionStemSnapshot;
    private String answerContent;
    private Boolean isCorrect;
    private BigDecimal objectiveScore;
    private BigDecimal subjectiveAiScore;
    private String subjectiveAiComment;
    private BigDecimal finalScore;
    private BigDecimal manualScore;
    private String manualComment;
    private Boolean reviewed;
    private LocalDateTime updatedAt;
}
