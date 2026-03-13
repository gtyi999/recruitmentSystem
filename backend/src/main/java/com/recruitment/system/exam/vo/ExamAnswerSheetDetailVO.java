package com.recruitment.system.exam.vo;

import lombok.Data;

import java.util.List;

@Data
public class ExamAnswerSheetDetailVO {

    private ExamAnswerSheetVO sheet;
    private List<ExamQuestionVO> questions;
    private List<ExamAnswerItemVO> answers;
    private ExamScoreResultVO scoreResult;
}
