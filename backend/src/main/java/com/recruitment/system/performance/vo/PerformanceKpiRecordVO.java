package com.recruitment.system.performance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PerformanceKpiRecordVO {

    private Long id;
    private Long assessmentId;
    private String objectiveType;
    private String objectiveName;
    private BigDecimal targetValue;
    private BigDecimal actualValue;
    private BigDecimal completionRate;
    private BigDecimal weight;
    private String comment;
    private LocalDateTime createdAt;
}
