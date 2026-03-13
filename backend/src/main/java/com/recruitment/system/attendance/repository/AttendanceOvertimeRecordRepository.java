package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceOvertimeRecordEntity;
import com.recruitment.system.attendance.enums.AttendanceApprovalStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceOvertimeRecordRepository extends JpaRepository<AttendanceOvertimeRecordEntity, Long> {

    Optional<AttendanceOvertimeRecordEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<AttendanceOvertimeRecordEntity> findByTenantIdAndDeletedFalseOrderByStartTimeDesc(Long tenantId);

    List<AttendanceOvertimeRecordEntity> findByTenantIdAndEmployeeIdInAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
        Long tenantId,
        Collection<Long> employeeIds,
        AttendanceApprovalStatusEnum approvalStatus,
        LocalDateTime start,
        LocalDateTime end);

    List<AttendanceOvertimeRecordEntity> findByTenantIdAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
        Long tenantId,
        AttendanceApprovalStatusEnum approvalStatus,
        LocalDateTime start,
        LocalDateTime end);
}
