package com.recruitment.system.attendance.repository;

import com.recruitment.system.attendance.entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {

    Optional<EmployeeEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Optional<EmployeeEntity> findByTenantIdAndEmployeeNoAndDeletedFalse(Long tenantId, String employeeNo);

    List<EmployeeEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);

    List<EmployeeEntity> findByTenantIdAndIdInAndDeletedFalse(Long tenantId, Collection<Long> ids);
}
