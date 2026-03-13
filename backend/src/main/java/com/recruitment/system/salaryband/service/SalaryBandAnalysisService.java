package com.recruitment.system.salaryband.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.salaryband.dto.SalaryBandAdjustmentRequest;
import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.dto.SalaryBandAnalysisQueryRequest;
import com.recruitment.system.salaryband.dto.SalaryBandConfirmRequest;
import com.recruitment.system.salaryband.vo.SalaryBandAnalysisListItemVO;
import com.recruitment.system.salaryband.vo.SalaryBandAnalysisVO;

public interface SalaryBandAnalysisService {

    SalaryBandAnalysisVO createAnalysis(SalaryBandAnalysisCreateRequest request);

    SalaryBandAnalysisVO getAnalysis(Long analysisId);

    PageResponse<SalaryBandAnalysisListItemVO> pageAnalysis(SalaryBandAnalysisQueryRequest request);

    SalaryBandAnalysisVO adjustAnalysis(Long analysisId, SalaryBandAdjustmentRequest request);

    SalaryBandAnalysisVO confirmAnalysis(Long analysisId, SalaryBandConfirmRequest request);
}
