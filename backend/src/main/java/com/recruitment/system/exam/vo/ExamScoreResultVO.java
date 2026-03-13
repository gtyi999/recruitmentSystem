package com.recruitment.system.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamScoreResultVO {

    private Long id;
    private Long answerSheetId;
    private BigDecimal objectiveTotalScore;
    private BigDecimal subjectiveAiTotalScore;
    private BigDecimal finalTotalScore;
    private Boolean passSuggestion;
    private List<String> weakKnowledgePoints;
    private String aiComment;
    private String aiRecommendation;
    private String reviewComment;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime evaluatedAt;
    private List<ExamQuestionScoreVO> questionScores;
}
