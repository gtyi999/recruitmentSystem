package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ai_performance_template")
public class PerformanceTemplateEntity extends BaseTenantAuditEntity {

    @Column(name = "template_name", nullable = false, length = 128)
    private String templateName;

    @Column(name = "template_version", nullable = false, length = 32)
    private String templateVersion;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "scoring_config_json", nullable = false, columnDefinition = "json")
    private String scoringConfigJson;

    @Column(name = "active", nullable = false)
    private Boolean active;
}
