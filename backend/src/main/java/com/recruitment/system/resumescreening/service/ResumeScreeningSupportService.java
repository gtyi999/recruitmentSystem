package com.recruitment.system.resumescreening.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeAttachmentEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeAttachmentRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningTaskRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ResumeScreeningSupportService {

    private final CandidateRepository candidateRepository;
    private final ResumeAttachmentRepository attachmentRepository;
    private final ResumeParseResultRepository parseResultRepository;
    private final ResumeScreeningTaskRepository taskRepository;
    private final ResumeScreeningResultRepository resultRepository;
    private final TalentProfileRepository talentProfileRepository;
    private final TalentProfileVersionRepository talentProfileVersionRepository;
    private final ObjectMapper objectMapper;

    public ResumeScreeningSupportService(CandidateRepository candidateRepository,
                                         ResumeAttachmentRepository attachmentRepository,
                                         ResumeParseResultRepository parseResultRepository,
                                         ResumeScreeningTaskRepository taskRepository,
                                         ResumeScreeningResultRepository resultRepository,
                                         TalentProfileRepository talentProfileRepository,
                                         TalentProfileVersionRepository talentProfileVersionRepository,
                                         ObjectMapper objectMapper) {
        this.candidateRepository = candidateRepository;
        this.attachmentRepository = attachmentRepository;
        this.parseResultRepository = parseResultRepository;
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.talentProfileRepository = talentProfileRepository;
        this.talentProfileVersionRepository = talentProfileVersionRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(ResumeScreeningErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public CandidateEntity getCandidateOrThrow(Long tenantId, Long candidateId) {
        return candidateRepository.findByIdAndTenantIdAndDeletedFalse(candidateId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.CANDIDATE_NOT_FOUND));
    }

    public ResumeAttachmentEntity getAttachmentOrThrow(Long tenantId, Long attachmentId) {
        return attachmentRepository.findByIdAndTenantIdAndDeletedFalse(attachmentId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.RESUME_ATTACHMENT_NOT_FOUND));
    }

    public ResumeParseResultEntity getParseResultOrThrow(Long tenantId, Long parseResultId) {
        return parseResultRepository.findByIdAndTenantIdAndDeletedFalse(parseResultId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.RESUME_PARSE_RESULT_NOT_FOUND));
    }

    public ResumeScreeningTaskEntity getTaskOrThrow(Long tenantId, Long taskId) {
        return taskRepository.findByIdAndTenantIdAndDeletedFalse(taskId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.SCREENING_TASK_NOT_FOUND));
    }

    public ResumeScreeningResultEntity getScreeningResultOrThrow(Long tenantId, Long resultId) {
        return resultRepository.findByIdAndTenantIdAndDeletedFalse(resultId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.SCREENING_RESULT_NOT_FOUND));
    }

    public TalentProfileVersionEntity getConfirmedProfileVersionOrThrow(Long tenantId, Long versionId) {
        TalentProfileVersionEntity version = talentProfileVersionRepository.findByTenantIdAndIdAndDeletedFalse(tenantId, versionId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.TALENT_PROFILE_NOT_FOUND));
        if (version.getVersionStatus() != TalentProfileVersionStatusEnum.CONFIRMED) {
            throw new BusinessException(ResumeScreeningErrorCode.TALENT_PROFILE_NOT_FOUND.code(),
                "Only confirmed talent profile version can be used");
        }
        return version;
    }

    public TalentProfileEntity getTalentProfileOrThrow(Long tenantId, Long profileId) {
        return talentProfileRepository.findByIdAndTenantIdAndDeletedFalse(profileId, tenantId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.TALENT_PROFILE_NOT_FOUND));
    }

    public String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize json", e);
        }
    }

    public <T> T readValue(String json, Class<T> targetClass) {
        try {
            return objectMapper.readValue(json, targetClass);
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
