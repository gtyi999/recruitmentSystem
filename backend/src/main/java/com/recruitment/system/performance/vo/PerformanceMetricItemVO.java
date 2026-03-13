package com.recruitment.system.performance.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceMetricItemVO {

    private String metricName;
    private BigDecimal completionRate;
    private BigDecimal weight;
    private String comment;
}
