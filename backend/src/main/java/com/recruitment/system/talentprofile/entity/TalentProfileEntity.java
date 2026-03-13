package com.recruitment.system.talentprofile.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ai_talent_profile")
public class TalentProfileEntity extends BaseTenantAuditEntity {

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_status", nullable = false, length = 32)
    private TalentProfileStatusEnum profileStatus;

    @Column(name = "latest_version_no", nullable = false)
    private Integer latestVersionNo;

    @Column(name = "confirmed_version_no", nullable = false)
    private Integer confirmedVersionNo;

    @Column(name = "latest_summary", length = 1000)
    private String latestSummary;
}
