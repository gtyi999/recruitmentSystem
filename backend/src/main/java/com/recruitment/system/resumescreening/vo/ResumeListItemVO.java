package com.recruitment.system.resumescreening.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeListItemVO {

    private Long candidateId;
    private String candidateName;
    private String phone;
    private String email;
    private String sourceChannel;
    private Long resumeAttachmentId;
    private String fileName;
    private String fileType;
    private String parseStatus;
    private LocalDateTime parsedAt;
    private LocalDateTime updatedAt;
}
