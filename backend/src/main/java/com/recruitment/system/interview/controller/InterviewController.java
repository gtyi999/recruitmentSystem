package com.recruitment.system.interview.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.interview.dto.InterviewAnswerBatchSaveRequest;
import com.recruitment.system.interview.dto.InterviewEvaluateRequest;
import com.recruitment.system.interview.dto.InterviewEvaluationAdjustRequest;
import com.recruitment.system.interview.dto.InterviewPlanCreateRequest;
import com.recruitment.system.interview.dto.InterviewPlanStatusUpdateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionCreateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionGenerateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionUpdateRequest;
import com.recruitment.system.interview.dto.InterviewRecordUpdateRequest;
import com.recruitment.system.interview.service.InterviewService;
import com.recruitment.system.interview.vo.InterviewAnswerVO;
import com.recruitment.system.interview.vo.InterviewEvaluationVO;
import com.recruitment.system.interview.vo.InterviewPlanDetailVO;
import com.recruitment.system.interview.vo.InterviewPlanVO;
import com.recruitment.system.interview.vo.InterviewQuestionVO;
import com.recruitment.system.interview.vo.InterviewRecordVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/ai/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/plans")
    public ApiResponse<InterviewPlanVO> createPlan(@Valid @RequestBody InterviewPlanCreateRequest request) {
        return ApiResponse.success(interviewService.createPlan(request));
    }

    @GetMapping("/plans")
    public ApiResponse<List<InterviewPlanVO>> listPlans() {
        return ApiResponse.success(interviewService.listPlans());
    }

    @GetMapping("/plans/{planId}")
    public ApiResponse<InterviewPlanDetailVO> getPlanDetail(@PathVariable Long planId) {
        return ApiResponse.success(interviewService.getPlanDetail(planId));
    }

    @PutMapping("/plans/{planId}/status")
    public ApiResponse<InterviewPlanVO> updateStatus(@PathVariable Long planId,
                                                     @Valid @RequestBody InterviewPlanStatusUpdateRequest request) {
        return ApiResponse.success(interviewService.updatePlanStatus(planId, request));
    }

    @PostMapping("/plans/{planId}/questions/generate")
    public ApiResponse<List<InterviewQuestionVO>> generateQuestions(@PathVariable Long planId,
                                                                    @Valid @RequestBody InterviewQuestionGenerateRequest request) {
        return ApiResponse.success(interviewService.generateQuestions(planId, request));
    }

    @GetMapping("/plans/{planId}/questions")
    public ApiResponse<List<InterviewQuestionVO>> listQuestions(@PathVariable Long planId) {
        return ApiResponse.success(interviewService.listQuestions(planId));
    }

    @PostMapping("/plans/{planId}/questions")
    public ApiResponse<InterviewQuestionVO> addQuestion(@PathVariable Long planId,
                                                        @Valid @RequestBody InterviewQuestionCreateRequest request) {
        return ApiResponse.success(interviewService.addManualQuestion(planId, request));
    }

    @PutMapping("/questions/{questionId}")
    public ApiResponse<InterviewQuestionVO> updateQuestion(@PathVariable Long questionId,
                                                           @Valid @RequestBody InterviewQuestionUpdateRequest request) {
        return ApiResponse.success(interviewService.updateQuestion(questionId, request));
    }

    @DeleteMapping("/questions/{questionId}")
    public ApiResponse<Void> deleteQuestion(@PathVariable Long questionId) {
        interviewService.deleteQuestion(questionId);
        return ApiResponse.success(null);
    }

    @PutMapping("/plans/{planId}/record")
    public ApiResponse<InterviewRecordVO> updateRecord(@PathVariable Long planId,
                                                       @Valid @RequestBody InterviewRecordUpdateRequest request) {
        return ApiResponse.success(interviewService.updateRecord(planId, request));
    }

    @PostMapping("/plans/{planId}/answers")
    public ApiResponse<List<InterviewAnswerVO>> saveAnswers(@PathVariable Long planId,
                                                            @Valid @RequestBody InterviewAnswerBatchSaveRequest request) {
        return ApiResponse.success(interviewService.saveAnswers(planId, request));
    }

    @GetMapping("/plans/{planId}/answers")
    public ApiResponse<List<InterviewAnswerVO>> listAnswers(@PathVariable Long planId) {
        return ApiResponse.success(interviewService.listAnswers(planId));
    }

    @PostMapping("/plans/{planId}/evaluate")
    public ApiResponse<InterviewEvaluationVO> evaluate(@PathVariable Long planId,
                                                       @Valid @RequestBody InterviewEvaluateRequest request) {
        return ApiResponse.success(interviewService.evaluate(planId, request));
    }

    @GetMapping("/plans/{planId}/evaluation")
    public ApiResponse<InterviewEvaluationVO> getEvaluation(@PathVariable Long planId) {
        return ApiResponse.success(interviewService.getEvaluation(planId));
    }

    @PutMapping("/plans/{planId}/evaluation/adjust")
    public ApiResponse<InterviewEvaluationVO> adjustEvaluation(@PathVariable Long planId,
                                                               @Valid @RequestBody InterviewEvaluationAdjustRequest request) {
        return ApiResponse.success(interviewService.adjustEvaluation(planId, request));
    }
}
