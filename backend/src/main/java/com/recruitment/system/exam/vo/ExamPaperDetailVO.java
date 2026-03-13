package com.recruitment.system.exam.vo;

import lombok.Data;

import java.util.List;

@Data
public class ExamPaperDetailVO {

    private ExamPaperVO paper;
    private List<ExamQuestionVO> questions;
    private List<ExamAnswerSheetVO> answerSheets;
}
