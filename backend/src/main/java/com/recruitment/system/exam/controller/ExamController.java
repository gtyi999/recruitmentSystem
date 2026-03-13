package com.recruitment.system.exam.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.exam.dto.ExamAnswerBatchSaveRequest;
import com.recruitment.system.exam.dto.ExamAnswerSheetCreateRequest;
import com.recruitment.system.exam.dto.ExamPaperGenerateRequest;
import com.recruitment.system.exam.dto.ExamQuestionCreateRequest;
import com.recruitment.system.exam.dto.ExamQuestionUpdateRequest;
import com.recruitment.system.exam.dto.ExamScoreReviewRequest;
import com.recruitment.system.exam.dto.ExamSubmitRequest;
import com.recruitment.system.exam.service.ExamService;
import com.recruitment.system.exam.vo.ExamAnswerItemVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetDetailVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetVO;
import com.recruitment.system.exam.vo.ExamPaperDetailVO;
import com.recruitment.system.exam.vo.ExamPaperVO;
import com.recruitment.system.exam.vo.ExamQuestionVO;
import com.recruitment.system.exam.vo.ExamScoreResultVO;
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
@RequestMapping("/api/v1/ai/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping("/papers/generate")
    public ApiResponse<ExamPaperVO> generatePaper(@Valid @RequestBody ExamPaperGenerateRequest request) {
        return ApiResponse.success(examService.generatePaper(request));
    }

    @GetMapping("/papers")
    public ApiResponse<List<ExamPaperVO>> listPapers() {
        return ApiResponse.success(examService.listPapers());
    }

    @GetMapping("/papers/{paperId}")
    public ApiResponse<ExamPaperDetailVO> getPaper(@PathVariable Long paperId) {
        return ApiResponse.success(examService.getPaperDetail(paperId));
    }

    @PostMapping("/papers/{paperId}/questions")
    public ApiResponse<ExamQuestionVO> addQuestion(@PathVariable Long paperId,
                                                   @Valid @RequestBody ExamQuestionCreateRequest request) {
        return ApiResponse.success(examService.addQuestion(paperId, request));
    }

    @PutMapping("/questions/{questionId}")
    public ApiResponse<ExamQuestionVO> updateQuestion(@PathVariable Long questionId,
                                                      @Valid @RequestBody ExamQuestionUpdateRequest request) {
        return ApiResponse.success(examService.updateQuestion(questionId, request));
    }

    @DeleteMapping("/questions/{questionId}")
    public ApiResponse<Void> deleteQuestion(@PathVariable Long questionId) {
        examService.deleteQuestion(questionId);
        return ApiResponse.success(null);
    }

    @PostMapping("/papers/{paperId}/answer-sheets")
    public ApiResponse<ExamAnswerSheetVO> createAnswerSheet(@PathVariable Long paperId,
                                                            @Valid @RequestBody ExamAnswerSheetCreateRequest request) {
        return ApiResponse.success(examService.createAnswerSheet(paperId, request));
    }

    @GetMapping("/answer-sheets/{sheetId}")
    public ApiResponse<ExamAnswerSheetDetailVO> getAnswerSheet(@PathVariable Long sheetId) {
        return ApiResponse.success(examService.getAnswerSheetDetail(sheetId));
    }

    @PostMapping("/answer-sheets/{sheetId}/answers")
    public ApiResponse<List<ExamAnswerItemVO>> saveAnswers(@PathVariable Long sheetId,
                                                           @Valid @RequestBody ExamAnswerBatchSaveRequest request) {
        return ApiResponse.success(examService.saveAnswers(sheetId, request));
    }

    @PostMapping("/answer-sheets/{sheetId}/submit")
    public ApiResponse<ExamScoreResultVO> submit(@PathVariable Long sheetId,
                                                 @Valid @RequestBody ExamSubmitRequest request) {
        return ApiResponse.success(examService.submitAndGrade(sheetId, request));
    }

    @GetMapping("/answer-sheets/{sheetId}/score")
    public ApiResponse<ExamScoreResultVO> getScore(@PathVariable Long sheetId) {
        return ApiResponse.success(examService.getScoreResult(sheetId));
    }

    @PutMapping("/answer-sheets/{sheetId}/score/review")
    public ApiResponse<ExamScoreResultVO> reviewScore(@PathVariable Long sheetId,
                                                      @Valid @RequestBody ExamScoreReviewRequest request) {
        return ApiResponse.success(examService.reviewScore(sheetId, request));
    }
}
