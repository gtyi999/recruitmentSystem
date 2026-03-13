import { ApiResponse } from './job';

export type ExamQuestionType = 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TRUE_FALSE' | 'SHORT_ANSWER' | 'SCENARIO_ANALYSIS';

export interface ExamPaper {
  id: number;
  paperName: string;
  jobId: number;
  talentProfileVersionId: number;
  paperStatus: 'DRAFT' | 'PUBLISHED';
  questionCount: number;
  objectiveTotalScore: number;
  subjectiveTotalScore: number;
  totalScore: number;
  passScore: number;
  remark?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ExamQuestion {
  id: number;
  paperId: number;
  questionNo: number;
  questionType: ExamQuestionType;
  questionStem: string;
  options: string[];
  correctAnswer: string[];
  referenceAnswer?: string;
  knowledgePoints: string[];
  questionScore: number;
  sourceType: 'AI' | 'MANUAL';
  active: boolean;
}

export interface ExamAnswerSheet {
  id: number;
  paperId: number;
  candidateId: number;
  candidateName: string;
  sheetStatus: 'IN_PROGRESS' | 'SUBMITTED' | 'GRADED' | 'REVIEWED';
  startedAt?: string;
  submittedAt?: string;
  gradedAt?: string;
}

export interface ExamAnswerItem {
  id: number;
  answerSheetId: number;
  questionId: number;
  questionType: ExamQuestionType;
  questionStemSnapshot: string;
  answerContent: string;
  isCorrect?: boolean;
  objectiveScore?: number;
  subjectiveAiScore?: number;
  subjectiveAiComment?: string;
  finalScore?: number;
  manualScore?: number;
  manualComment?: string;
  reviewed?: boolean;
}

export interface ExamQuestionScore {
  questionId: number;
  questionType: ExamQuestionType;
  questionScore: number;
  obtainedScore: number;
  comment?: string;
}

export interface ExamScoreResult {
  id: number;
  answerSheetId: number;
  objectiveTotalScore: number;
  subjectiveAiTotalScore: number;
  finalTotalScore: number;
  passSuggestion: boolean;
  weakKnowledgePoints: string[];
  aiComment?: string;
  aiRecommendation?: string;
  reviewComment?: string;
  reviewedBy?: string;
  reviewedAt?: string;
  evaluatedAt?: string;
  questionScores: ExamQuestionScore[];
}

export interface ExamPaperDetail {
  paper: ExamPaper;
  questions: ExamQuestion[];
  answerSheets: ExamAnswerSheet[];
}

export interface ExamAnswerSheetDetail {
  sheet: ExamAnswerSheet;
  questions: ExamQuestion[];
  answers: ExamAnswerItem[];
  scoreResult?: ExamScoreResult;
}

export interface ExamApiResponse<T> extends ApiResponse<T> {}
