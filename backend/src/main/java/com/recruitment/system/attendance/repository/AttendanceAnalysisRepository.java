package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.AttendanceAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceAnalysisRepository extends JpaRepository<AttendanceAnalysisEntity, Long> {

    Optional<AttendanceAnalysisEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<AttendanceAnalysisEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);
}
