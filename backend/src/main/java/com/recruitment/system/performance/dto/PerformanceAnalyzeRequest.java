package com.recruitment.system.performance.dto;

import lombok.Data;

@Data
public class PerformanceAnalyzeRequest {

    private String model;

    private Double temperature;

    private Integer maxTokens;

    private String customInstruction;
}
