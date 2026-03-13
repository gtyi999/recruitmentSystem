package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.vo.SalaryBandAiSummaryVO;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;

public interface SalaryBandAiSummaryService {

    SalaryBandAiSummaryVO summarize(Long analysisId,
                                    SalaryBandAnalysisCreateRequest request,
                                    SalaryBandRuleCalcVO ruleCalc,
                                    String candidateJson,
                                    String jobJson);
}
