package com.recruitment.system.exam.adapter;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiExamPaperGenerateResult {

    private List<AiExamQuestionItem> questions;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
