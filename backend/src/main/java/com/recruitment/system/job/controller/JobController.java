package com.recruitment.system.job.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.job.dto.JobCloseRequest;
import com.recruitment.system.job.dto.JobCreateRequest;
import com.recruitment.system.job.dto.JobPageQueryRequest;
import com.recruitment.system.job.dto.JobRequirementUpdateRequest;
import com.recruitment.system.job.dto.JobUpdateRequest;
import com.recruitment.system.job.service.JobService;
import com.recruitment.system.job.vo.JobDetailVO;
import com.recruitment.system.job.vo.JobListItemVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ApiResponse<Long> createJob(@Valid @RequestBody JobCreateRequest request) {
        return ApiResponse.success(jobService.createJob(request));
    }

    @PutMapping("/{jobId}")
    public ApiResponse<Void> updateJob(@PathVariable Long jobId, @Valid @RequestBody JobUpdateRequest request) {
        jobService.updateJob(jobId, request);
        return ApiResponse.success(null);
    }

    @GetMapping("/{jobId}")
    public ApiResponse<JobDetailVO> getJobDetail(@PathVariable Long jobId) {
        return ApiResponse.success(jobService.getJobDetail(jobId));
    }

    @GetMapping
    public ApiResponse<PageResponse<JobListItemVO>> pageQuery(@Valid JobPageQueryRequest request) {
        return ApiResponse.success(jobService.pageQuery(request));
    }

    @PostMapping("/{jobId}/online")
    public ApiResponse<Void> onlineJob(@PathVariable Long jobId) {
        jobService.onlineJob(jobId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{jobId}/offline")
    public ApiResponse<Void> offlineJob(@PathVariable Long jobId) {
        jobService.offlineJob(jobId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{jobId}/close")
    public ApiResponse<Void> closeJob(@PathVariable Long jobId, @Valid @RequestBody JobCloseRequest request) {
        jobService.closeJob(jobId, request);
        return ApiResponse.success(null);
    }

    @PutMapping("/{jobId}/requirements")
    public ApiResponse<Void> updateRequirement(@PathVariable Long jobId,
                                               @Valid @RequestBody JobRequirementUpdateRequest request) {
        jobService.updateRequirement(jobId, request);
        return ApiResponse.success(null);
    }
}
