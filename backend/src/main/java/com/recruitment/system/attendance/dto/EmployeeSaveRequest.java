package com.recruitment.system.attendance.dto;

import com.recruitment.system.attendance.enums.EmployeeEmploymentStatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EmployeeSaveRequest {

    @NotBlank
    @Size(max = 64)
    private String employeeNo;

    @NotBlank
    @Size(max = 100)
    private String employeeName;

    @NotBlank
    @Size(max = 100)
    private String departmentName;

    @Size(max = 100)
    private String teamName;

    @Size(max = 64)
    private String managerUserId;

    @NotNull
    private EmployeeEmploymentStatusEnum employmentStatus;
}
