package com.recruitment.system.performance.service;

import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.dto.PerformanceAssessmentCreateRequest;
import com.recruitment.system.performance.dto.PerformanceAttendanceLinkSaveRequest;
import com.recruitment.system.performance.dto.PerformanceKpiRecordSaveRequest;
import com.recruitment.system.performance.dto.PerformanceManualReviewRequest;
import com.recruitment.system.performance.dto.PerformanceSupervisorReviewSaveRequest;
import com.recruitment.system.performance.dto.PerformanceTemplateSaveRequest;
import com.recruitment.system.performance.vo.PerformanceAssessmentVO;
import com.recruitment.system.performance.vo.PerformanceAttendanceLinkVO;
import com.recruitment.system.performance.vo.PerformanceKpiRecordVO;
import com.recruitment.system.performance.vo.PerformanceSupervisorReviewVO;
import com.recruitment.system.performance.vo.PerformanceTemplateVO;

import java.util.List;

public interface PerformanceService {

    PerformanceTemplateVO createTemplate(PerformanceTemplateSaveRequest request);

    PerformanceTemplateVO updateTemplate(Long templateId, PerformanceTemplateSaveRequest request);

    List<PerformanceTemplateVO> listTemplates();

    PerformanceAssessmentVO createAssessment(PerformanceAssessmentCreateRequest request);

    List<PerformanceAssessmentVO> listAssessments();

    PerformanceAssessmentVO getAssessment(Long assessmentId);

    PerformanceKpiRecordVO addKpiRecord(Long assessmentId, PerformanceKpiRecordSaveRequest request);

    List<PerformanceKpiRecordVO> listKpiRecords(Long assessmentId);

    PerformanceAttendanceLinkVO addAttendanceLink(Long assessmentId, PerformanceAttendanceLinkSaveRequest request);

    List<PerformanceAttendanceLinkVO> listAttendanceLinks(Long assessmentId);

    PerformanceSupervisorReviewVO addSupervisorReview(Long assessmentId, PerformanceSupervisorReviewSaveRequest request);

    List<PerformanceSupervisorReviewVO> listSupervisorReviews(Long assessmentId);

    PerformanceAssessmentVO analyze(Long assessmentId, PerformanceAnalyzeRequest request);

    PerformanceAssessmentVO manualReview(Long assessmentId, PerformanceManualReviewRequest request);
}
