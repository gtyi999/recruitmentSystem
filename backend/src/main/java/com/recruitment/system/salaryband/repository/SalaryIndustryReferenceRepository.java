package com.recruitment.system.salaryband.repository;

import com.recruitment.system.salaryband.entity.SalaryIndustryReferenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryIndustryReferenceRepository extends JpaRepository<SalaryIndustryReferenceEntity, Long> {

    Optional<SalaryIndustryReferenceEntity> findFirstByTenantIdAndIndustryCodeAndExperienceMinYearsLessThanEqualAndExperienceMaxYearsGreaterThanEqualAndDeletedFalse(
        Long tenantId, String industryCode, Integer yearsA, Integer yearsB);
}
