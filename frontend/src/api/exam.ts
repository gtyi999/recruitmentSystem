import http from './http';
import {
  ExamAnswerItem,
  ExamAnswerSheet,
  ExamAnswerSheetDetail,
  ExamApiResponse,
  ExamPaper,
  ExamPaperDetail,
  ExamQuestion,
  ExamScoreResult,
} from '../types/exam';

export async function generateExamPaper(payload: {
  jobId: number;
  paperName?: string;
  passScore?: number;
  singleChoiceCount?: number;
  multipleChoiceCount?: number;
  trueFalseCount?: number;
  shortAnswerCount?: number;
  scenarioAnalysisCount?: number;
  customInstruction?: string;
}): Promise<ExamPaper> {
  const res = await http.post<ExamApiResponse<ExamPaper>>('/api/v1/ai/exams/papers/generate', payload);
  return res.data.data;
}

export async function listExamPapers(): Promise<ExamPaper[]> {
  const res = await http.get<ExamApiResponse<ExamPaper[]>>('/api/v1/ai/exams/papers');
  return res.data.data;
}

export async function getExamPaperDetail(paperId: number): Promise<ExamPaperDetail> {
  const res = await http.get<ExamApiResponse<ExamPaperDetail>>(`/api/v1/ai/exams/papers/${paperId}`);
  return res.data.data;
}

export async function addExamQuestion(
  paperId: number,
  payload: { questionType: string; questionStem: string; options?: string[]; correctAnswer?: string[]; referenceAnswer?: string; knowledgePoints?: string[]; questionScore: number },
): Promise<ExamQuestion> {
  const res = await http.post<ExamApiResponse<ExamQuestion>>(`/api/v1/ai/exams/papers/${paperId}/questions`, payload);
  return res.data.data;
}

export async function updateExamQuestion(
  questionId: number,
  payload: { questionType: string; questionStem: string; options?: string[]; correctAnswer?: string[]; referenceAnswer?: string; knowledgePoints?: string[]; questionScore: number },
): Promise<ExamQuestion> {
  const res = await http.put<ExamApiResponse<ExamQuestion>>(`/api/v1/ai/exams/questions/${questionId}`, payload);
  return res.data.data;
}

export async function deleteExamQuestion(questionId: number): Promise<void> {
  await http.delete<ExamApiResponse<void>>(`/api/v1/ai/exams/questions/${questionId}`);
}

export async function createExamAnswerSheet(paperId: number, candidateId: number): Promise<ExamAnswerSheet> {
  const res = await http.post<ExamApiResponse<ExamAnswerSheet>>(`/api/v1/ai/exams/papers/${paperId}/answer-sheets`, { candidateId });
  return res.data.data;
}

export async function getExamAnswerSheetDetail(sheetId: number): Promise<ExamAnswerSheetDetail> {
  const res = await http.get<ExamApiResponse<ExamAnswerSheetDetail>>(`/api/v1/ai/exams/answer-sheets/${sheetId}`);
  return res.data.data;
}

export async function saveExamAnswers(sheetId: number, answers: Array<{ questionId: number; answerContent: string }>): Promise<ExamAnswerItem[]> {
  const res = await http.post<ExamApiResponse<ExamAnswerItem[]>>(`/api/v1/ai/exams/answer-sheets/${sheetId}/answers`, { answers });
  return res.data.data;
}

export async function submitExam(sheetId: number, payload?: { customInstruction?: string }): Promise<ExamScoreResult> {
  const res = await http.post<ExamApiResponse<ExamScoreResult>>(`/api/v1/ai/exams/answer-sheets/${sheetId}/submit`, payload ?? {});
  return res.data.data;
}

export async function getExamScore(sheetId: number): Promise<ExamScoreResult> {
  const res = await http.get<ExamApiResponse<ExamScoreResult>>(`/api/v1/ai/exams/answer-sheets/${sheetId}/score`);
  return res.data.data;
}

export async function reviewExamScore(
  sheetId: number,
  payload: { itemReviews?: Array<{ questionId: number; manualScore: number; manualComment?: string }>; reviewComment?: string; forcePassSuggestion?: boolean },
): Promise<ExamScoreResult> {
  const res = await http.put<ExamApiResponse<ExamScoreResult>>(`/api/v1/ai/exams/answer-sheets/${sheetId}/score/review`, payload);
  return res.data.data;
}
