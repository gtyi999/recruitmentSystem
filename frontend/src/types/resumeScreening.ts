export interface ResumeUploadRequest {
  candidateName: string;
  gender?: string;
  phone?: string;
  email?: string;
  sourceChannel?: string;
  currentCompany?: string;
  currentTitle?: string;
  totalWorkYears?: number;
  highestEducation?: string;
  fileName: string;
  fileUrl?: string;
  fileType: string;
  fileSize?: number;
  rawResumeText: string;
}

export interface ResumeUploadResponse {
  candidateId: number;
  resumeAttachmentId: number;
  parseResultId: number;
  parseStatus: string;
}

export interface ResumeListItem {
  candidateId: number;
  candidateName: string;
  phone?: string;
  email?: string;
  sourceChannel?: string;
  resumeAttachmentId: number;
  fileName: string;
  fileType: string;
  parseStatus: string;
  parsedAt?: string;
  updatedAt?: string;
}

export interface ResumeParseResult {
  id: number;
  candidateId: number;
  resumeAttachmentId: number;
  parseStatus: string;
  parseRetryCount: number;
  rawText: string;
  structuredJson?: string;
  parserName?: string;
  parserVersion?: string;
  errorCode?: string;
  errorMessage?: string;
  parsedAt?: string;
}

export interface ResumeScreeningTask {
  id: number;
  taskName: string;
  jobId: number;
  talentProfileId: number;
  talentProfileVersionId: number;
  taskStatus: string;
  totalCount: number;
  successCount: number;
  failedCount: number;
  progressPercent: number;
  retryCount: number;
  errorMessage?: string;
  startedAt?: string;
  endedAt?: string;
  createdAt?: string;
}

export interface ResumeScreeningResult {
  id: number;
  screeningTaskId: number;
  candidateId: number;
  candidateName: string;
  resumeAttachmentId: number;
  resumeParseResultId: number;
  resultStatus: string;
  matchScore?: number;
  matchLevel?: string;
  matchedItems: string[];
  unmatchedItems: string[];
  riskTips: string[];
  recommendationReason?: string;
  suggestNextRound?: boolean;
  hrMarkStatus?: string;
  hrRemark?: string;
  errorCode?: string;
  errorMessage?: string;
  completedAt?: string;
}

export interface ResumeScreeningTaskCreateRequest {
  jobId: number;
  talentProfileVersionId: number;
  taskName?: string;
  candidateIds?: number[];
  model?: string;
  temperature?: number;
  maxTokens?: number;
}
