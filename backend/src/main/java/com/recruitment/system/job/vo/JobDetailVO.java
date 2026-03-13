package com.recruitment.system.job.vo;

import com.recruitment.system.job.enums.EmploymentTypeEnum;
import com.recruitment.system.job.enums.JobStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobDetailVO {

    private Long id;
    private String jobCode;
    private String jobName;
    private String department;
    private EmploymentTypeEnum employmentType;
    private String workLocation;
    private Integer headcount;
    private String ownerUserId;
    private String ownerUserName;
    private JobStatusEnum status;
    private LocalDateTime onlineAt;
    private LocalDateTime offlineAt;
    private LocalDateTime closedAt;
    private String closeReason;
    private JobRequirementVO requirement;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
