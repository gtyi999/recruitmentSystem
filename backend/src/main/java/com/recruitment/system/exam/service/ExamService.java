package com.recruitment.system.exam.service;

import com.recruitment.system.exam.dto.ExamAnswerBatchSaveRequest;
import com.recruitment.system.exam.dto.ExamAnswerSheetCreateRequest;
import com.recruitment.system.exam.dto.ExamPaperGenerateRequest;
import com.recruitment.system.exam.dto.ExamQuestionCreateRequest;
import com.recruitment.system.exam.dto.ExamQuestionUpdateRequest;
import com.recruitment.system.exam.dto.ExamScoreReviewRequest;
import com.recruitment.system.exam.dto.ExamSubmitRequest;
import com.recruitment.system.exam.vo.ExamAnswerItemVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetDetailVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetVO;
import com.recruitment.system.exam.vo.ExamPaperDetailVO;
import com.recruitment.system.exam.vo.ExamPaperVO;
import com.recruitment.system.exam.vo.ExamQuestionVO;
import com.recruitment.system.exam.vo.ExamScoreResultVO;

import java.util.List;

public interface ExamService {

    ExamPaperVO generatePaper(ExamPaperGenerateRequest request);

    List<ExamPaperVO> listPapers();

    ExamPaperDetailVO getPaperDetail(Long paperId);

    ExamQuestionVO addQuestion(Long paperId, ExamQuestionCreateRequest request);

    ExamQuestionVO updateQuestion(Long questionId, ExamQuestionUpdateRequest request);

    void deleteQuestion(Long questionId);

    ExamAnswerSheetVO createAnswerSheet(Long paperId, ExamAnswerSheetCreateRequest request);

    ExamAnswerSheetDetailVO getAnswerSheetDetail(Long sheetId);

    List<ExamAnswerItemVO> saveAnswers(Long sheetId, ExamAnswerBatchSaveRequest request);

    ExamScoreResultVO submitAndGrade(Long sheetId, ExamSubmitRequest request);

    ExamScoreResultVO getScoreResult(Long sheetId);

    ExamScoreResultVO reviewScore(Long sheetId, ExamScoreReviewRequest request);
}
