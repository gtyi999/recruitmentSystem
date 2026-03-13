export type JobStatus = 'DRAFT' | 'ONLINE' | 'OFFLINE' | 'CLOSED';

export type EmploymentType = 'FULL_TIME' | 'PART_TIME' | 'INTERN' | 'CONTRACT' | 'OUTSOURCING';

export type EducationRequirement = 'HIGH_SCHOOL' | 'JUNIOR_COLLEGE' | 'BACHELOR' | 'MASTER' | 'PHD' | 'UNLIMITED';

export interface ApiResponse<T> {
  code: string;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  total: number;
  pageNo: number;
  pageSize: number;
  records: T[];
}

export interface JobListItem {
  id: number;
  jobCode: string;
  jobName: string;
  department: string;
  employmentType: EmploymentType;
  workLocation: string;
  headcount: number;
  ownerUserId: string;
  ownerUserName: string;
  status: JobStatus;
  onlineAt?: string;
  updatedAt: string;
}

export interface JobRequirement {
  educationRequirement: EducationRequirement;
  majorRequirement?: string;
  experienceMinYears: number;
  experienceMaxYears: number;
  skillRequirements: string[];
  certificateRequirements: string[];
  softSkillRequirements: string[];
  salaryMin: number;
  salaryMax: number;
  salaryCurrency: string;
  remark?: string;
}

export interface JobDetail extends JobListItem {
  offlineAt?: string;
  closedAt?: string;
  closeReason?: string;
  requirement?: JobRequirement;
  createdAt: string;
}

export interface JobCreateRequest {
  jobCode?: string;
  jobName: string;
  department: string;
  employmentType: EmploymentType;
  workLocation: string;
  headcount: number;
  ownerUserId: string;
  ownerUserName: string;
}

export type JobUpdateRequest = Omit<JobCreateRequest, 'jobCode'>;

export type JobRequirementUpdateRequest = JobRequirement;

export interface JobQueryParams {
  pageNo: number;
  pageSize: number;
  keyword?: string;
  department?: string;
  employmentType?: EmploymentType;
  status?: JobStatus;
  workLocation?: string;
  ownerUserId?: string;
}
