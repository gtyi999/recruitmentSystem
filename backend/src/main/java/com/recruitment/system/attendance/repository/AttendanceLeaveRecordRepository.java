package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceLeaveRecordEntity;
import com.recruitment.system.attendance.enums.AttendanceApprovalStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceLeaveRecordRepository extends JpaRepository<AttendanceLeaveRecordEntity, Long> {

    Optional<AttendanceLeaveRecordEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<AttendanceLeaveRecordEntity> findByTenantIdAndDeletedFalseOrderByStartTimeDesc(Long tenantId);

    List<AttendanceLeaveRecordEntity> findByTenantIdAndEmployeeIdInAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
        Long tenantId,
        Collection<Long> employeeIds,
        AttendanceApprovalStatusEnum approvalStatus,
        LocalDateTime start,
        LocalDateTime end);

    List<AttendanceLeaveRecordEntity> findByTenantIdAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
        Long tenantId,
        AttendanceApprovalStatusEnum approvalStatus,
        LocalDateTime start,
        LocalDateTime end);
}
