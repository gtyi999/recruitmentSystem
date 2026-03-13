package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.entity.SalaryEducationExperienceFactorEntity;
import com.recruitment.system.salaryband.entity.SalaryIndustryReferenceEntity;
import com.recruitment.system.salaryband.entity.SalaryRegionCoefficientEntity;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalaryBandRuleServiceImpl implements SalaryBandRuleService {

    private final SalaryBandSupportService supportService;
    private final SalaryBandRuleCalculator ruleCalculator;

    public SalaryBandRuleServiceImpl(SalaryBandSupportService supportService,
                                     SalaryBandRuleCalculator ruleCalculator) {
        this.supportService = supportService;
        this.ruleCalculator = ruleCalculator;
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryBandRuleCalcVO calculate(SalaryBandAnalysisCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        var jobRequirement = supportService.getJobRequirementOrThrow(tenantId, request.getJobId());

        SalaryIndustryReferenceEntity industryReference = supportService.getIndustryReferenceOrThrow(
            tenantId, request.getIndustryCode(), request.getYearsOfExperience());
        SalaryRegionCoefficientEntity regionCoefficient = supportService.getRegionCoefficientOrThrow(
            tenantId, request.getRegionCode());
        SalaryEducationExperienceFactorEntity educationFactor = supportService.getEducationFactorOrThrow(
            tenantId, request.getEducationLevel(), request.getYearsOfExperience());

        return ruleCalculator.calculate(
            jobRequirement.getSalaryMin(),
            jobRequirement.getSalaryMax(),
            industryReference,
            regionCoefficient,
            educationFactor
        );
    }
}
