package com.recruitment.system.attendance.entity;

import com.recruitment.system.attendance.enums.EmployeeEmploymentStatusEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "hr_employee")
public class EmployeeEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_no", nullable = false, length = 64)
    private String employeeNo;

    @Column(name = "employee_name", nullable = false, length = 100)
    private String employeeName;

    @Column(name = "department_name", nullable = false, length = 100)
    private String departmentName;

    @Column(name = "team_name", length = 100)
    private String teamName;

    @Column(name = "manager_user_id", length = 64)
    private String managerUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false, length = 32)
    private EmployeeEmploymentStatusEnum employmentStatus;
}
