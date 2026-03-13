package com.recruitment.system.exam.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.exam.entity.ExamAnswerSheetEntity;
import com.recruitment.system.exam.entity.ExamPaperEntity;
import com.recruitment.system.exam.entity.ExamQuestionEntity;
import com.recruitment.system.exam.enums.ExamErrorCode;
import com.recruitment.system.exam.repository.ExamAnswerSheetRepository;
import com.recruitment.system.exam.repository.ExamPaperRepository;
import com.recruitment.system.exam.repository.ExamQuestionRepository;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ExamSupportService {

    private final ExamPaperRepository paperRepository;
    private final ExamQuestionRepository questionRepository;
    private final ExamAnswerSheetRepository answerSheetRepository;
    private final JobRepository jobRepository;
    private final JobRequirementRepository jobRequirementRepository;
    private final CandidateRepository candidateRepository;
    private final TalentProfileRepository talentProfileRepository;
    private final TalentProfileVersionRepository talentProfileVersionRepository;
    private final ObjectMapper objectMapper;

    public ExamSupportService(ExamPaperRepository paperRepository,
                              ExamQuestionRepository questionRepository,
                              ExamAnswerSheetRepository answerSheetRepository,
                              JobRepository jobRepository,
                              JobRequirementRepository jobRequirementRepository,
                              CandidateRepository candidateRepository,
                              TalentProfileRepository talentProfileRepository,
                              TalentProfileVersionRepository talentProfileVersionRepository,
                              ObjectMapper objectMapper) {
        this.paperRepository = paperRepository;
        this.questionRepository = questionRepository;
        this.answerSheetRepository = answerSheetRepository;
        this.jobRepository = jobRepository;
        this.jobRequirementRepository = jobRequirementRepository;
        this.candidateRepository = candidateRepository;
        this.talentProfileRepository = talentProfileRepository;
        this.talentProfileVersionRepository = talentProfileVersionRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(ExamErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public ExamPaperEntity getPaperOrThrow(Long tenantId, Long paperId) {
        return paperRepository.findByIdAndTenantIdAndDeletedFalse(paperId, tenantId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.PAPER_NOT_FOUND));
    }

    public ExamQuestionEntity getQuestionOrThrow(Long tenantId, Long questionId) {
        return questionRepository.findByIdAndTenantIdAndDeletedFalse(questionId, tenantId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.QUESTION_NOT_FOUND));
    }

    public ExamAnswerSheetEntity getAnswerSheetOrThrow(Long tenantId, Long sheetId) {
        return answerSheetRepository.findByIdAndTenantIdAndDeletedFalse(sheetId, tenantId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.ANSWER_SHEET_NOT_FOUND));
    }

    public JobEntity getJobOrThrow(Long tenantId, Long jobId) {
        return jobRepository.findByIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.JOB_NOT_FOUND));
    }

    public JobRequirementEntity getJobRequirementOrNull(Long tenantId, Long jobId) {
        return jobRequirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId).orElse(null);
    }

    public CandidateEntity getCandidateOrThrow(Long tenantId, Long candidateId) {
        return candidateRepository.findByIdAndTenantIdAndDeletedFalse(candidateId, tenantId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.CANDIDATE_NOT_FOUND));
    }

    public TalentProfileVersionEntity resolveProfileVersionOrThrow(Long tenantId, Long jobId, Long versionId) {
        if (versionId != null) {
            TalentProfileVersionEntity version = talentProfileVersionRepository
                .findByTenantIdAndIdAndDeletedFalse(tenantId, versionId)
                .orElseThrow(() -> new BusinessException(ExamErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
            if (version.getVersionStatus() != TalentProfileVersionStatusEnum.CONFIRMED) {
                throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "Only confirmed profile version is allowed");
            }
            if (!jobId.equals(version.getJobId())) {
                throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "Profile version does not match job");
            }
            return version;
        }

        TalentProfileEntity profile = talentProfileRepository.findByTenantIdAndJobIdAndDeletedFalse(tenantId, jobId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));

        if (profile.getConfirmedVersionNo() == null || profile.getConfirmedVersionNo() <= 0) {
            throw new BusinessException(ExamErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND);
        }

        return talentProfileVersionRepository
            .findByTenantIdAndProfileIdAndVersionNoAndDeletedFalse(tenantId, profile.getId(), profile.getConfirmedVersionNo())
            .orElseThrow(() -> new BusinessException(ExamErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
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
