package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceClockRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceClockRecordRepository extends JpaRepository<AttendanceClockRecordEntity, Long> {

    Optional<AttendanceClockRecordEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<AttendanceClockRecordEntity> findByTenantIdAndDeletedFalseOrderByClockTimeDesc(Long tenantId);

    List<AttendanceClockRecordEntity> findByTenantIdAndEmployeeIdInAndClockTimeBetweenAndDeletedFalse(Long tenantId,
                                                                                                        Collection<Long> employeeIds,
                                                                                                        LocalDateTime from,
                                                                                                        LocalDateTime to);

    List<AttendanceClockRecordEntity> findByTenantIdAndClockTimeBetweenAndDeletedFalse(Long tenantId,
                                                                                        LocalDateTime from,
                                                                                        LocalDateTime to);
}
