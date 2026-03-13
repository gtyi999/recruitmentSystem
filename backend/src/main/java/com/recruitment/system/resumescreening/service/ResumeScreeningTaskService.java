package com.recruitment.system.resumescreening.service;

import com.recruitment.system.resumescreening.dto.ResumeScreeningTaskCreateRequest;
import com.recruitment.system.resumescreening.vo.ResumeScreeningTaskVO;

import java.util.List;

public interface ResumeScreeningTaskService {

    ResumeScreeningTaskVO createTask(ResumeScreeningTaskCreateRequest request);

    ResumeScreeningTaskVO getTask(Long taskId);

    List<ResumeScreeningTaskVO> listTasks();

    ResumeScreeningTaskVO retryTask(Long taskId);
}
