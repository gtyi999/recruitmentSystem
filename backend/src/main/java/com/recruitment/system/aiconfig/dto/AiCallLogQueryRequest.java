package com.recruitment.system.aiconfig.dto;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class AiCallLogQueryRequest {

    private AiCapabilityCodeEnum capabilityCode;

    private String status;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateTo;

    private Integer limit = 100;
}

