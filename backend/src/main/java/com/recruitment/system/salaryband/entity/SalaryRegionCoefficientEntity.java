package com.recruitment.system.salaryband.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "salary_region_coefficient")
public class SalaryRegionCoefficientEntity extends BaseTenantAuditEntity {

    @Column(name = "region_code", nullable = false, length = 64)
    private String regionCode;

    @Column(name = "region_name", nullable = false, length = 128)
    private String regionName;

    @Column(name = "low_coefficient", nullable = false, precision = 8, scale = 4)
    private BigDecimal lowCoefficient;

    @Column(name = "median_coefficient", nullable = false, precision = 8, scale = 4)
    private BigDecimal medianCoefficient;

    @Column(name = "high_coefficient", nullable = false, precision = 8, scale = 4)
    private BigDecimal highCoefficient;
}
