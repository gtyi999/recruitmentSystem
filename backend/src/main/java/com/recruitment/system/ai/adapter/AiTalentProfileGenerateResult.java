package com.recruitment.system.ai.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiTalentProfileGenerateResult {

    private String resultContentJson;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
