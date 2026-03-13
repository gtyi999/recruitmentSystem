package com.recruitment.system.aiconfig.vo;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiCallLogVO {

    private String source;
    private Long bizId;
    private AiCapabilityCodeEnum capabilityCode;
    private String model;
    private String status;
    private Integer retryCount;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
}

