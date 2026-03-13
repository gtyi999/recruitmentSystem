package com.recruitment.system.exam.adapter;

import lombok.Data;

import java.util.List;

@Data
public class AiExamQuestionItem {

    private String questionType;
    private String questionStem;
    private List<String> options;
    private List<String> correctAnswer;
    private String referenceAnswer;
    private List<String> knowledgePoints;
}
