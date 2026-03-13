package com.recruitment.system.job.dto;

import com.recruitment.system.job.enums.EmploymentTypeEnum;
import com.recruitment.system.job.enums.JobStatusEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobPageQueryRequest {

    @Min(1)
    private Integer pageNo = 1;

    @Min(1)
    @Max(100)
    private Integer pageSize = 10;

    @Size(max = 100)
    private String keyword;

    @Size(max = 100)
    private String department;

    private EmploymentTypeEnum employmentType;

    private JobStatusEnum status;

    @Size(max = 128)
    private String workLocation;

    @Size(max = 64)
    private String ownerUserId;
}
