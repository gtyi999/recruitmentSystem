package com.recruitment.system.resumescreening.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeParseResultVO {

    private Long id;
    private Long candidateId;
    private Long resumeAttachmentId;
    private String parseStatus;
    private Integer parseRetryCount;
    private String rawText;
    private String structuredJson;
    private String parserName;
    private String parserVersion;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime parsedAt;
}
