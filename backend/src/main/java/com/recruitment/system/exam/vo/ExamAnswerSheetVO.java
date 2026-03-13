package com.recruitment.system.exam.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamAnswerSheetVO {

    private Long id;
    private Long paperId;
    private Long candidateId;
    private String candidateName;
    private String sheetStatus;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;
    private LocalDateTime createdAt;
}
