package com.recruitment.system.resumescreening.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ResumeScreeningResultQueryRequest {

    @Min(1)
    private Integer pageNo = 1;

    @Min(1)
    @Max(200)
    private Integer pageSize = 20;

    private String resultStatus;

    private String matchLevel;

    private String hrMarkStatus;
}
