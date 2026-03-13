package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.performance.enums.PerformanceObjectiveTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "ai_performance_kpi_record")
public class PerformanceKpiRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "objective_type", nullable = false, length = 16)
    private PerformanceObjectiveTypeEnum objectiveType;

    @Column(name = "objective_name", nullable = false, length = 128)
    private String objectiveName;

    @Column(name = "target_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal targetValue;

    @Column(name = "actual_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal actualValue;

    @Column(name = "completion_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal completionRate;

    @Column(name = "weight", nullable = false, precision = 6, scale = 4)
    private BigDecimal weight;

    @Column(name = "comment", length = 1000)
    private String comment;
}
