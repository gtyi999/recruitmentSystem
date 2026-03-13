package com.recruitment.system.performance.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class PerformanceTemplateVO {

    private Long id;
    private String templateName;
    private String templateVersion;
    private String description;
    private Map<String, Object> scoringConfig;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
