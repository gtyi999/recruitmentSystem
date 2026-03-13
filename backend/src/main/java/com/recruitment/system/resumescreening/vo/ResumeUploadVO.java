package com.recruitment.system.resumescreening.vo;

import lombok.Data;

@Data
public class ResumeUploadVO {

    private Long candidateId;
    private Long resumeAttachmentId;
    private Long parseResultId;
    private String parseStatus;
}
