package com.recruitment.system.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewAnswerVO {

    private Long id;
    private Long planId;
    private Long questionId;
    private String questionCategory;
    private Integer questionNo;
    private String questionTextSnapshot;
    private String candidateAnswer;
    private String interviewerNote;
    private LocalDateTime answeredAt;
    private LocalDateTime updatedAt;
}
