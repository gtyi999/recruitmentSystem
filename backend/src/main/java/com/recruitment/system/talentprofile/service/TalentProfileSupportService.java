package com.recruitment.system.talentprofile.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileErrorCode;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TalentProfileSupportService {

    private final TalentProfileRepository profileRepository;
    private final TalentProfileVersionRepository versionRepository;
    private final JobRepository jobRepository;
    private final JobRequirementRepository requirementRepository;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public TalentProfileSupportService(TalentProfileRepository profileRepository,
                                       TalentProfileVersionRepository versionRepository,
                                       JobRepository jobRepository,
                                       JobRequirementRepository requirementRepository,
                                       ObjectMapper objectMapper,
                                       Validator validator) {
        this.profileRepository = profileRepository;
        this.versionRepository = versionRepository;
        this.jobRepository = jobRepository;
        this.requirementRepository = requirementRepository;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_TENANT_MISSING);
        }
        return tenantId;
    }

    public JobEntity getJobOrThrow(Long tenantId, Long jobId) {
        return jobRepository.findByIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_JOB_NOT_FOUND));
    }

    public Optional<JobRequirementEntity> findJobRequirement(Long tenantId, Long jobId) {
        return requirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId);
    }

    public TalentProfileEntity getProfileByJobIdOrThrow(Long tenantId, Long jobId) {
        return profileRepository.findByTenantIdAndJobIdAndDeletedFalse(tenantId, jobId)
            .orElseThrow(() -> new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_NOT_FOUND));
    }

    public TalentProfileEntity getProfileByIdOrThrow(Long tenantId, Long profileId) {
        return profileRepository.findByIdAndTenantIdAndDeletedFalse(profileId, tenantId)
            .orElseThrow(() -> new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_NOT_FOUND));
    }

    public TalentProfileVersionEntity getVersionOrThrow(Long tenantId, Long versionId) {
        return versionRepository.findByTenantIdAndIdAndDeletedFalse(tenantId, versionId)
            .orElseThrow(() -> new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
    }

    public TalentProfileVersionEntity getVersionOrThrow(Long tenantId, Long profileId, Integer versionNo) {
        return versionRepository.findByTenantIdAndProfileIdAndVersionNoAndDeletedFalse(tenantId, profileId, versionNo)
            .orElseThrow(() -> new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_VERSION_NOT_FOUND));
    }

    public List<TalentProfileVersionEntity> listVersions(Long tenantId, Long jobId) {
        return versionRepository.findByTenantIdAndJobIdAndDeletedFalseOrderByVersionNoDesc(tenantId, jobId);
    }

    public String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize profile data", e);
        }
    }

    public TalentProfileContentDTO parseAndValidateContent(String rawJson) {
        try {
            String normalized = normalizeJson(rawJson);
            TalentProfileContentDTO content = objectMapper.readValue(normalized, TalentProfileContentDTO.class);
            Set<ConstraintViolation<TalentProfileContentDTO>> violations = validator.validate(content);
            if (!violations.isEmpty()) {
                throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_INVALID_CONTENT.code(),
                    "Invalid profile content: " + violations.iterator().next().getMessage());
            }
            return content;
        } catch (JsonProcessingException e) {
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_INVALID_CONTENT.code(),
                "AI result is not valid JSON");
        }
    }

    public TalentProfileVersionVO toVersionVO(TalentProfileVersionEntity entity) {
        TalentProfileVersionVO vo = new TalentProfileVersionVO();
        vo.setId(entity.getId());
        vo.setProfileId(entity.getProfileId());
        vo.setJobId(entity.getJobId());
        vo.setVersionNo(entity.getVersionNo());
        vo.setVersionStatus(entity.getVersionStatus().name());
        vo.setHrInstruction(entity.getHrInstruction());
        vo.setProfileContent(parseAndValidateContent(entity.getProfileContentJson()));
        vo.setUsedForResumeScreening(entity.getUsedForResumeScreening());
        vo.setUsedForAiInterview(entity.getUsedForAiInterview());
        vo.setUsedForAiExam(entity.getUsedForAiExam());
        vo.setConfirmRemark(entity.getConfirmRemark());
        vo.setConfirmedBy(entity.getConfirmedBy());
        vo.setConfirmedAt(entity.getConfirmedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    public String extractSummary(TalentProfileContentDTO content) {
        if (content.getProfileSummary() == null) {
            return null;
        }
        return content.getProfileSummary().length() > 500
            ? content.getProfileSummary().substring(0, 500)
            : content.getProfileSummary();
    }

    private String normalizeJson(String rawJson) {
        String content = rawJson == null ? "" : rawJson.trim();
        if (content.startsWith("```json")) {
            content = content.substring(7).trim();
        }
        if (content.startsWith("```")) {
            content = content.substring(3).trim();
        }
        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3).trim();
        }
        return content;
    }
}
