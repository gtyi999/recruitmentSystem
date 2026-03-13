package com.recruitment.system.interview.adapter;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiInterviewQuestionResult {

    private List<AiInterviewQuestionItem> questions;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
