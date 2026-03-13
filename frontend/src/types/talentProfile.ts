export interface TalentProfileContent {
  targetPosition: string;
  educationRequirement: string;
  majorRequirement: string;
  workYearsRequirement: string;
  industryBackgroundRequirement: string;
  projectExperienceRequirement: string;
  coreSkills: string[];
  plusItems: string[];
  vetoItems: string[];
  softSkills: string[];
  managementExperienceRequirement: string;
  languageRequirement: string;
  certificateRequirement: string[];
  candidateTags: string[];
  profileSummary: string;
  priorityReasoning: string;
}

export interface TalentProfileGenerationResult {
  profileId: number;
  versionId: number;
  versionNo: number;
  versionStatus: string;
  generationRecordId: number;
  profileContent: TalentProfileContent;
}

export interface TalentProfileVersion {
  id: number;
  profileId: number;
  jobId: number;
  versionNo: number;
  versionStatus: string;
  hrInstruction?: string;
  profileContent: TalentProfileContent;
  usedForResumeScreening: boolean;
  usedForAiInterview: boolean;
  usedForAiExam: boolean;
  confirmRemark?: string;
  confirmedBy?: string;
  confirmedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface TalentProfileDetail {
  profileId: number;
  jobId: number;
  profileStatus: string;
  latestVersionNo: number;
  confirmedVersionNo: number;
  latestSummary?: string;
  latestVersion?: TalentProfileVersion;
  confirmedVersion?: TalentProfileVersion;
  versionList: TalentProfileVersion[];
}

export interface TalentProfileGenerateRequest {
  jobId: number;
  hrInstruction?: string;
  model?: string;
  temperature?: number;
  maxTokens?: number;
}
