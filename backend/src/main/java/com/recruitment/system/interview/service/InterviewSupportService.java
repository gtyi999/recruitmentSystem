package com.recruitment.system.interview.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.entity.InterviewPlanEntity;
import com.recruitment.system.interview.entity.InterviewQuestionEntity;
import com.recruitment.system.interview.entity.InterviewRecordEntity;
import com.recruitment.system.interview.enums.InterviewErrorCode;
import com.recruitment.system.interview.repository.InterviewPlanRepository;
import com.recruitment.system.interview.repository.InterviewQuestionRepository;
import com.recruitment.system.interview.repository.InterviewRecordRepository;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class InterviewSupportService {

    private final InterviewPlanRepository planRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewRecordRepository recordRepository;
    private final JobRepository jobRepository;
    private final JobRequirementRepository jobRequirementRepository;
    private final CandidateRepository candidateRepository;
    private final ResumeParseResultRepository parseResultRepository;
    private final TalentProfileRepository talentProfileRepository;
    private final TalentProfileVersionRepository talentProfileVersionRepository;
    private final ObjectMapper objectMapper;

    public InterviewSupportService(InterviewPlanRepository planRepository,
                                   InterviewQuestionRepository questionRepository,
                                   InterviewRecordRepository recordRepository,
                                   JobRepository jobRepository,
                                   JobRequirementRepository jobRequirementRepository,
                                   CandidateRepository candidateRepository,
                                   ResumeParseResultRepository parseResultRepository,
                                   TalentProfileRepository talentProfileRepository,
                                   TalentProfileVersionRepository talentProfileVersionRepository,
                                   ObjectMapper objectMapper) {
        this.planRepository = planRepository;
        this.questionRepository = questionRepository;
        this.recordRepository = recordRepository;
        this.jobRepository = jobRepository;
        this.jobRequirementRepository = jobRequirementRepository;
        this.candidateRepository = candidateRepository;
        this.parseResultRepository = parseResultRepository;
        this.talentProfileRepository = talentProfileRepository;
        this.talentProfileVersionRepository = talentProfileVersionRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(InterviewErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public InterviewPlanEntity getPlanOrThrow(Long tenantId, Long planId) {
        return planRepository.findByIdAndTenantIdAndDeletedFalse(planId, tenantId)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.PLAN_NOT_FOUND));
    }

    public InterviewQuestionEntity getQuestionOrThrow(Long tenantId, Long questionId) {
        return questionRepository.findByIdAndTenantIdAndDeletedFalse(questionId, tenantId)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.QUESTION_NOT_FOUND));
    }

    public InterviewRecordEntity getRecordOrCreate(Long tenantId,
                                                   Long planId,
                                                   String interviewer,
                                                   String interviewMode) {
        return recordRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId)
            .orElseGet(() -> {
                InterviewRecordEntity entity = new InterviewRecordEntity();
                entity.setPlanId(planId);
                entity.setRecordStatus(com.recruitment.system.interview.enums.InterviewRecordStatusEnum.DRAFT);
                entity.setInterviewer(interviewer);
                entity.setInterviewMode(interviewMode);
                return recordRepository.save(entity);
            });
    }

    public JobEntity getJobOrThrow(Long tenantId, Long jobId) {
        return jobRepository.findByIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.JOB_NOT_FOUND));
    }

    public JobRequirementEntity getJobRequirementOrNull(Long tenantId, Long jobId) {
        return jobRequirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId).orElse(null);
    }

    public CandidateEntity getCandidateOrThrow(Long tenantId, Long candidateId) {
        return candidateRepository.findByIdAndTenantIdAndDeletedFalse(candidateId, tenantId)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.CANDIDATE_NOT_FOUND));
    }

    public TalentProfileVersionEntity resolveTalentProfileVersionOrThrow(Long tenantId,
                                                                         Long jobId,
                                                                         Long talentProfileVersionId) {
        if (talentProfileVersionId != null) {
            TalentProfileVersionEntity version = talentProfileVersionRepository
                .findByTenantIdAndIdAndDeletedFalse(tenantId, talentProfileVersionId)
                .orElseThrow(() -> new BusinessException(InterviewErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
            if (version.getVersionStatus() != TalentProfileVersionStatusEnum.CONFIRMED) {
                throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Only confirmed talent profile version is allowed");
            }
            if (!jobId.equals(version.getJobId())) {
                throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Talent profile version does not match job");
            }
            return version;
        }

        TalentProfileEntity profile = talentProfileRepository.findByTenantIdAndJobIdAndDeletedFalse(tenantId, jobId)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
        if (profile.getConfirmedVersionNo() == null || profile.getConfirmedVersionNo() <= 0) {
            throw new BusinessException(InterviewErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND);
        }
        return talentProfileVersionRepository
            .findByTenantIdAndProfileIdAndVersionNoAndDeletedFalse(tenantId, profile.getId(), profile.getConfirmedVersionNo())
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
    }

    public ResumeParseResultEntity getLatestSuccessResumeParseResultOrThrow(Long tenantId, Long candidateId) {
        List<ResumeParseResultEntity> parseResults = parseResultRepository
            .findByTenantIdAndCandidateIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, candidateId);
        return parseResults.stream()
            .filter(item -> item.getParseStatus() == ResumeParseStatusEnum.SUCCESS)
            .findFirst()
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.RESUME_PARSE_RESULT_NOT_FOUND));
    }

    public String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize json", e);
        }
    }

    public <T> T readValue(String json, Class<T> cls) {
        try {
            return objectMapper.readValue(json, cls);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to parse json", e);
        }
    }

    public List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
