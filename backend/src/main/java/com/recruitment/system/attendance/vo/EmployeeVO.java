package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EmployeeVO {

    private Long id;
    private String employeeNo;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private String managerUserId;
    private String employmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
