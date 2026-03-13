package com.recruitment.system.talentprofile.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_talent_profile_version")
public class TalentProfileVersionEntity extends BaseTenantAuditEntity {

    @Column(name = "profile_id", nullable = false)
    private Long profileId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "version_no", nullable = false)
    private Integer versionNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "version_status", nullable = false, length = 32)
    private TalentProfileVersionStatusEnum versionStatus;

    @Column(name = "hr_instruction", columnDefinition = "TEXT")
    private String hrInstruction;

    @Column(name = "profile_content_json", nullable = false, columnDefinition = "json")
    private String profileContentJson;

    @Column(name = "used_for_resume_screening", nullable = false)
    private Boolean usedForResumeScreening;

    @Column(name = "used_for_ai_interview", nullable = false)
    private Boolean usedForAiInterview;

    @Column(name = "used_for_ai_exam", nullable = false)
    private Boolean usedForAiExam;

    @Column(name = "confirm_remark", length = 500)
    private String confirmRemark;

    @Column(name = "confirmed_by", length = 64)
    private String confirmedBy;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
}
