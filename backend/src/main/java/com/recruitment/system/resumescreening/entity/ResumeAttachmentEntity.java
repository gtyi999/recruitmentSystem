package com.recruitment.system.resumescreening.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.resumescreening.enums.ResumeUploadStatusEnum;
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
@Table(name = "hr_resume_attachment")
public class ResumeAttachmentEntity extends BaseTenantAuditEntity {

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_url", length = 512)
    private String fileUrl;

    @Column(name = "file_type", nullable = false, length = 64)
    private String fileType;

    @Column(name = "file_size")
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", nullable = false, length = 32)
    private ResumeUploadStatusEnum uploadStatus;

    @Column(name = "raw_resume_text", columnDefinition = "LONGTEXT")
    private String rawResumeText;
}
