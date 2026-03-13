package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;

public interface SalaryBandRuleService {

    SalaryBandRuleCalcVO calculate(SalaryBandAnalysisCreateRequest request);
}
