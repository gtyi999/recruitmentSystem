package com.recruitment.system.salaryband.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SalaryBandAnalysisQueryRequest {

    @Min(1)
    private Integer pageNo = 1;

    @Min(1)
    @Max(100)
    private Integer pageSize = 10;

    private Long jobId;

    private Long candidateId;

    private String analysisStatus;
}
