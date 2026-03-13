package com.recruitment.system.interview.adapter;

import lombok.Data;

import java.util.List;

@Data
public class AiInterviewQuestionItem {

    private String questionCategory;
    private String questionText;
    private List<String> expectedPoints;
}
