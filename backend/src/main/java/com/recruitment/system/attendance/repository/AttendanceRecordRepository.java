package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecordEntity, Long> {

    Optional<AttendanceRecordEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Optional<AttendanceRecordEntity> findByTenantIdAndEmployeeIdAndWorkDateAndDeletedFalse(Long tenantId, Long employeeId, LocalDate workDate);

    List<AttendanceRecordEntity> findByTenantIdAndDeletedFalseOrderByWorkDateDesc(Long tenantId);

    List<AttendanceRecordEntity> findByTenantIdAndWorkDateBetweenAndDeletedFalse(Long tenantId, LocalDate dateFrom, LocalDate dateTo);

    List<AttendanceRecordEntity> findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(Long tenantId,
                                                                                                  Collection<Long> employeeIds,
                                                                                                  LocalDate dateFrom,
                                                                                                  LocalDate dateTo);
}
