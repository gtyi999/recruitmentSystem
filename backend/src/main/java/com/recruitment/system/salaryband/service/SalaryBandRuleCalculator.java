package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.entity.SalaryEducationExperienceFactorEntity;
import com.recruitment.system.salaryband.entity.SalaryIndustryReferenceEntity;
import com.recruitment.system.salaryband.entity.SalaryRegionCoefficientEntity;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class SalaryBandRuleCalculator {

    public SalaryBandRuleCalcVO calculate(BigDecimal jobLow,
                                          BigDecimal jobHigh,
                                          SalaryIndustryReferenceEntity industryReference,
                                          SalaryRegionCoefficientEntity regionCoefficient,
                                          SalaryEducationExperienceFactorEntity educationFactor) {
        BigDecimal jobMedian = jobLow.add(jobHigh).divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);

        BigDecimal industryLow = industryReference.getReferenceSalaryLow();
        BigDecimal industryMedian = industryReference.getReferenceSalaryMedian();
        BigDecimal industryHigh = industryReference.getReferenceSalaryHigh();

        BigDecimal mergedLow = avg(jobLow, industryLow);
        BigDecimal mergedMedian = avg(jobMedian, industryMedian);
        BigDecimal mergedHigh = avg(jobHigh, industryHigh);

        BigDecimal regionLow = mergedLow.multiply(regionCoefficient.getLowCoefficient());
        BigDecimal regionMedian = mergedMedian.multiply(regionCoefficient.getMedianCoefficient());
        BigDecimal regionHigh = mergedHigh.multiply(regionCoefficient.getHighCoefficient());

        BigDecimal adjustmentMultiplier = BigDecimal.ONE.add(educationFactor.getAdjustmentPercent());
        BigDecimal finalLow = regionLow.multiply(adjustmentMultiplier).setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalMedian = regionMedian.multiply(adjustmentMultiplier).setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalHigh = regionHigh.multiply(adjustmentMultiplier).setScale(2, RoundingMode.HALF_UP);

        SalaryBandRuleCalcVO vo = new SalaryBandRuleCalcVO();
        vo.setBaseSalaryLow(jobLow);
        vo.setBaseSalaryMedian(jobMedian);
        vo.setBaseSalaryHigh(jobHigh);
        vo.setIndustryReferenceLow(industryLow);
        vo.setIndustryReferenceMedian(industryMedian);
        vo.setIndustryReferenceHigh(industryHigh);
        vo.setRegionLowCoefficient(regionCoefficient.getLowCoefficient());
        vo.setRegionMedianCoefficient(regionCoefficient.getMedianCoefficient());
        vo.setRegionHighCoefficient(regionCoefficient.getHighCoefficient());
        vo.setEducationExperienceAdjustmentPercent(educationFactor.getAdjustmentPercent());
        vo.setRuleSalaryLow(finalLow);
        vo.setRuleSalaryMedian(finalMedian);
        vo.setRuleSalaryHigh(finalHigh);
        vo.setRuleExplain("规则层 = 岗位基础薪资与行业参考均值后，再叠加地域系数与学历年限因子");
        return vo;
    }

    private BigDecimal avg(BigDecimal a, BigDecimal b) {
        return a.add(b).divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
    }
}
