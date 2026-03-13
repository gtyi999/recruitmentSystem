package com.recruitment.system.interview.service;

import com.recruitment.system.interview.dto.InterviewAnswerBatchSaveRequest;
import com.recruitment.system.interview.dto.InterviewEvaluateRequest;
import com.recruitment.system.interview.dto.InterviewEvaluationAdjustRequest;
import com.recruitment.system.interview.dto.InterviewPlanCreateRequest;
import com.recruitment.system.interview.dto.InterviewPlanStatusUpdateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionCreateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionGenerateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionUpdateRequest;
import com.recruitment.system.interview.dto.InterviewRecordUpdateRequest;
import com.recruitment.system.interview.vo.InterviewAnswerVO;
import com.recruitment.system.interview.vo.InterviewEvaluationVO;
import com.recruitment.system.interview.vo.InterviewPlanDetailVO;
import com.recruitment.system.interview.vo.InterviewPlanVO;
import com.recruitment.system.interview.vo.InterviewQuestionVO;
import com.recruitment.system.interview.vo.InterviewRecordVO;

import java.util.List;

public interface InterviewService {

    InterviewPlanVO createPlan(InterviewPlanCreateRequest request);

    List<InterviewPlanVO> listPlans();

    InterviewPlanDetailVO getPlanDetail(Long planId);

    InterviewPlanVO updatePlanStatus(Long planId, InterviewPlanStatusUpdateRequest request);

    List<InterviewQuestionVO> generateQuestions(Long planId, InterviewQuestionGenerateRequest request);

    List<InterviewQuestionVO> listQuestions(Long planId);

    InterviewQuestionVO addManualQuestion(Long planId, InterviewQuestionCreateRequest request);

    InterviewQuestionVO updateQuestion(Long questionId, InterviewQuestionUpdateRequest request);

    void deleteQuestion(Long questionId);

    InterviewRecordVO updateRecord(Long planId, InterviewRecordUpdateRequest request);

    List<InterviewAnswerVO> saveAnswers(Long planId, InterviewAnswerBatchSaveRequest request);

    List<InterviewAnswerVO> listAnswers(Long planId);

    InterviewEvaluationVO evaluate(Long planId, InterviewEvaluateRequest request);

    InterviewEvaluationVO getEvaluation(Long planId);

    InterviewEvaluationVO adjustEvaluation(Long planId, InterviewEvaluationAdjustRequest request);
}
