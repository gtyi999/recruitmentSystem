package com.recruitment.system.resumescreening.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.resumescreening.dto.ResumeListQueryRequest;
import com.recruitment.system.resumescreening.dto.ResumeUploadRequest;
import com.recruitment.system.resumescreening.service.ResumeManagementService;
import com.recruitment.system.resumescreening.vo.ResumeListItemVO;
import com.recruitment.system.resumescreening.vo.ResumeParseResultVO;
import com.recruitment.system.resumescreening.vo.ResumeUploadVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/resumes")
public class ResumeController {

    private final ResumeManagementService resumeManagementService;

    public ResumeController(ResumeManagementService resumeManagementService) {
        this.resumeManagementService = resumeManagementService;
    }

    @PostMapping("/upload")
    public ApiResponse<ResumeUploadVO> upload(@Valid @RequestBody ResumeUploadRequest request) {
        return ApiResponse.success(resumeManagementService.uploadResume(request));
    }

    @PostMapping("/{attachmentId}/parse")
    public ApiResponse<ResumeParseResultVO> parse(@PathVariable Long attachmentId) {
        return ApiResponse.success(resumeManagementService.parseResume(attachmentId));
    }

    @GetMapping("/{attachmentId}/parse-result")
    public ApiResponse<ResumeParseResultVO> getParseResult(@PathVariable Long attachmentId) {
        return ApiResponse.success(resumeManagementService.getParseResult(attachmentId));
    }

    @GetMapping
    public ApiResponse<PageResponse<ResumeListItemVO>> page(@Valid ResumeListQueryRequest request) {
        return ApiResponse.success(resumeManagementService.pageResumes(request));
    }
}
