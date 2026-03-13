package com.recruitment.system.performance.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.dto.PerformanceAssessmentCreateRequest;
import com.recruitment.system.performance.dto.PerformanceAttendanceLinkSaveRequest;
import com.recruitment.system.performance.dto.PerformanceKpiRecordSaveRequest;
import com.recruitment.system.performance.dto.PerformanceManualReviewRequest;
import com.recruitment.system.performance.dto.PerformanceSupervisorReviewSaveRequest;
import com.recruitment.system.performance.dto.PerformanceTemplateSaveRequest;
import com.recruitment.system.performance.service.PerformanceService;
import com.recruitment.system.performance.vo.PerformanceAssessmentVO;
import com.recruitment.system.performance.vo.PerformanceAttendanceLinkVO;
import com.recruitment.system.performance.vo.PerformanceKpiRecordVO;
import com.recruitment.system.performance.vo.PerformanceSupervisorReviewVO;
import com.recruitment.system.performance.vo.PerformanceTemplateVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/ai/performance")
public class PerformanceController {

    private final PerformanceService performanceService;

    public PerformanceController(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @PostMapping("/templates")
    public ApiResponse<PerformanceTemplateVO> createTemplate(@Valid @RequestBody PerformanceTemplateSaveRequest request) {
        return ApiResponse.success(performanceService.createTemplate(request));
    }

    @PutMapping("/templates/{templateId}")
    public ApiResponse<PerformanceTemplateVO> updateTemplate(@PathVariable Long templateId,
                                                              @Valid @RequestBody PerformanceTemplateSaveRequest request) {
        return ApiResponse.success(performanceService.updateTemplate(templateId, request));
    }

    @GetMapping("/templates")
    public ApiResponse<List<PerformanceTemplateVO>> listTemplates() {
        return ApiResponse.success(performanceService.listTemplates());
    }

    @PostMapping("/assessments")
    public ApiResponse<PerformanceAssessmentVO> createAssessment(@Valid @RequestBody PerformanceAssessmentCreateRequest request) {
        return ApiResponse.success(performanceService.createAssessment(request));
    }

    @GetMapping("/assessments")
    public ApiResponse<List<PerformanceAssessmentVO>> listAssessments() {
        return ApiResponse.success(performanceService.listAssessments());
    }

    @GetMapping("/assessments/{assessmentId}")
    public ApiResponse<PerformanceAssessmentVO> getAssessment(@PathVariable Long assessmentId) {
        return ApiResponse.success(performanceService.getAssessment(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/kpi-records")
    public ApiResponse<PerformanceKpiRecordVO> addKpiRecord(@PathVariable Long assessmentId,
                                                             @Valid @RequestBody PerformanceKpiRecordSaveRequest request) {
        return ApiResponse.success(performanceService.addKpiRecord(assessmentId, request));
    }

    @GetMapping("/assessments/{assessmentId}/kpi-records")
    public ApiResponse<List<PerformanceKpiRecordVO>> listKpiRecords(@PathVariable Long assessmentId) {
        return ApiResponse.success(performanceService.listKpiRecords(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/attendance-links")
    public ApiResponse<PerformanceAttendanceLinkVO> addAttendanceLink(@PathVariable Long assessmentId,
                                                                      @Valid @RequestBody PerformanceAttendanceLinkSaveRequest request) {
        return ApiResponse.success(performanceService.addAttendanceLink(assessmentId, request));
    }

    @GetMapping("/assessments/{assessmentId}/attendance-links")
    public ApiResponse<List<PerformanceAttendanceLinkVO>> listAttendanceLinks(@PathVariable Long assessmentId) {
        return ApiResponse.success(performanceService.listAttendanceLinks(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/supervisor-reviews")
    public ApiResponse<PerformanceSupervisorReviewVO> addSupervisorReview(@PathVariable Long assessmentId,
                                                                           @Valid @RequestBody PerformanceSupervisorReviewSaveRequest request) {
        return ApiResponse.success(performanceService.addSupervisorReview(assessmentId, request));
    }

    @GetMapping("/assessments/{assessmentId}/supervisor-reviews")
    public ApiResponse<List<PerformanceSupervisorReviewVO>> listSupervisorReviews(@PathVariable Long assessmentId) {
        return ApiResponse.success(performanceService.listSupervisorReviews(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/analyze")
    public ApiResponse<PerformanceAssessmentVO> analyze(@PathVariable Long assessmentId,
                                                        @Valid @RequestBody PerformanceAnalyzeRequest request) {
        return ApiResponse.success(performanceService.analyze(assessmentId, request));
    }

    @PutMapping("/assessments/{assessmentId}/manual-review")
    public ApiResponse<PerformanceAssessmentVO> manualReview(@PathVariable Long assessmentId,
                                                             @Valid @RequestBody PerformanceManualReviewRequest request) {
        return ApiResponse.success(performanceService.manualReview(assessmentId, request));
    }
}
