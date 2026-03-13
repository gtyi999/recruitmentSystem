package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.resumescreening.dto.ResumeListQueryRequest;
import com.recruitment.system.resumescreening.dto.ResumeUploadRequest;
import com.recruitment.system.resumescreening.vo.ResumeListItemVO;
import com.recruitment.system.resumescreening.vo.ResumeParseResultVO;
import com.recruitment.system.resumescreening.vo.ResumeUploadVO;

public interface ResumeManagementService {

    ResumeUploadVO uploadResume(ResumeUploadRequest request);

    ResumeParseResultVO parseResume(Long attachmentId);

    ResumeParseResultVO getParseResult(Long attachmentId);

    PageResponse<ResumeListItemVO> pageResumes(ResumeListQueryRequest request);
}
