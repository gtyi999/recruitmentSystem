package com.recruitment.system.resumescreening.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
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
@Table(name = "hr_candidate")
public class CandidateEntity extends BaseTenantAuditEntity {

    @Column(name = "candidate_name", nullable = false, length = 100)
    private String candidateName;

    @Column(name = "gender", length = 16)
    private String gender;

    @Column(name = "phone", length = 32)
    private String phone;

    @Column(name = "email", length = 128)
    private String email;

    @Column(name = "source_channel", length = 64)
    private String sourceChannel;

    @Column(name = "current_company", length = 128)
    private String currentCompany;

    @Column(name = "current_title", length = 128)
    private String currentTitle;

    @Column(name = "total_work_years")
    private Integer totalWorkYears;

    @Column(name = "highest_education", length = 64)
    private String highestEducation;

    @Enumerated(EnumType.STRING)
    @Column(name = "candidate_status", nullable = false, length = 32)
    private CandidateStatusEnum candidateStatus;
}
