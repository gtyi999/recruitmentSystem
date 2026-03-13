package com.recruitment.system.performance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class PerformanceTemplateSaveRequest {

    @NotBlank
    private String templateName;

    @NotBlank
    private String templateVersion;

    private String description;

    private Map<String, Object> scoringConfig;

    private Boolean active;
}
