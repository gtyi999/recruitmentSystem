package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AttendanceTopEmployeeVO {

    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private Integer count;
    private BigDecimal hours;
}
