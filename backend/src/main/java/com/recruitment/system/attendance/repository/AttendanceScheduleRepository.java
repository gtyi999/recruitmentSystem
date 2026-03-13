package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceScheduleRepository extends JpaRepository<AttendanceScheduleEntity, Long> {

    Optional<AttendanceScheduleEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Optional<AttendanceScheduleEntity> findByTenantIdAndEmployeeIdAndWorkDateAndDeletedFalse(Long tenantId, Long employeeId, LocalDate workDate);

    List<AttendanceScheduleEntity> findByTenantIdAndDeletedFalseOrderByWorkDateDesc(Long tenantId);

    List<AttendanceScheduleEntity> findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(Long tenantId,
                                                                                                    Collection<Long> employeeIds,
                                                                                                    LocalDate dateFrom,
                                                                                                    LocalDate dateTo);

    List<AttendanceScheduleEntity> findByTenantIdAndWorkDateBetweenAndDeletedFalse(Long tenantId, LocalDate dateFrom, LocalDate dateTo);
}
