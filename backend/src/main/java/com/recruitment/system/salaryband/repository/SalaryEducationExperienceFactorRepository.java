package com.recruitment.system.salaryband.repository;

import com.recruitment.system.salaryband.entity.SalaryEducationExperienceFactorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryEducationExperienceFactorRepository extends JpaRepository<SalaryEducationExperienceFactorEntity, Long> {

    Optional<SalaryEducationExperienceFactorEntity> findFirstByTenantIdAndEducationLevelAndExperienceMinYearsLessThanEqualAndExperienceMaxYearsGreaterThanEqualAndDeletedFalse(
        Long tenantId, String educationLevel, Integer yearsA, Integer yearsB);
}
