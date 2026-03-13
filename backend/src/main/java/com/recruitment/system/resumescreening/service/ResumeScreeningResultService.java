package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultMarkRequest;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultQueryRequest;
import com.recruitment.system.resumescreening.vo.ResumeScreeningResultVO;

public interface ResumeScreeningResultService {

    PageResponse<ResumeScreeningResultVO> pageResults(Long taskId, ResumeScreeningResultQueryRequest request);

    ResumeScreeningResultVO markResult(Long resultId, ResumeScreeningResultMarkRequest request);

    String exportCsv(Long taskId);
}
