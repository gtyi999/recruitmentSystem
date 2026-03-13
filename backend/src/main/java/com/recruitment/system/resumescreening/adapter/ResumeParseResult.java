package com.recruitment.system.resumescreening.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResumeParseResult {

    private String rawText;
    private String structuredJson;
    private String parserName;
    private String parserVersion;
    private Integer retryCount;
    private String requestPayload;
    private String responsePayload;
}
