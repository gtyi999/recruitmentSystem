package com.recruitment.system.salaryband.repository;

import com.recruitment.system.salaryband.entity.SalaryRegionCoefficientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryRegionCoefficientRepository extends JpaRepository<SalaryRegionCoefficientEntity, Long> {

    Optional<SalaryRegionCoefficientEntity> findByTenantIdAndRegionCodeAndDeletedFalse(Long tenantId, String regionCode);
}
