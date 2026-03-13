package com.recruitment.system.job.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.job.dto.JobCloseRequest;
import com.recruitment.system.job.dto.JobCreateRequest;
import com.recruitment.system.job.dto.JobPageQueryRequest;
import com.recruitment.system.job.dto.JobRequirementUpdateRequest;
import com.recruitment.system.job.dto.JobUpdateRequest;
import com.recruitment.system.job.vo.JobDetailVO;
import com.recruitment.system.job.vo.JobListItemVO;

public interface JobService {

    Long createJob(JobCreateRequest request);

    void updateJob(Long jobId, JobUpdateRequest request);

    JobDetailVO getJobDetail(Long jobId);

    PageResponse<JobListItemVO> pageQuery(JobPageQueryRequest request);

    void onlineJob(Long jobId);

    void offlineJob(Long jobId);

    void closeJob(Long jobId, JobCloseRequest request);

    void updateRequirement(Long jobId, JobRequirementUpdateRequest request);
}
