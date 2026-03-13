package com.recruitment.system.talentprofile.service;

import com.recruitment.system.ai.adapter.AiGatewayAdapter;
import com.recruitment.system.ai.adapter.AiTalentProfileGenerateCommand;
import com.recruitment.system.ai.adapter.AiTalentProfileGenerateResult;
import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import com.recruitment.system.talentprofile.dto.TalentProfileGenerateRequest;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileGenerationRecordEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileErrorCode;
import com.recruitment.system.talentprofile.enums.TalentProfileGenerationStatusEnum;
import com.recruitment.system.talentprofile.enums.TalentProfileStatusEnum;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileGenerationRecordRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import com.recruitment.system.talentprofile.vo.TalentProfileGenerationVO;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TalentProfileGenerationServiceImpl implements TalentProfileGenerationService {

    private static final String BIZ_TYPE = "TALENT_PROFILE";

    private final TalentProfileSupportService supportService;
    private final TalentProfilePromptService promptService;
    private final AiGatewayAdapter aiGatewayAdapter;
    private final TalentProfileRepository profileRepository;
    private final TalentProfileVersionRepository versionRepository;
    private final TalentProfileGenerationRecordRepository generationRecordRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public TalentProfileGenerationServiceImpl(TalentProfileSupportService supportService,
                                              TalentProfilePromptService promptService,
                                              AiGatewayAdapter aiGatewayAdapter,
                                              TalentProfileRepository profileRepository,
                                              TalentProfileVersionRepository versionRepository,
                                              TalentProfileGenerationRecordRepository generationRecordRepository,
                                              AuditLogService auditLogService,
                                              OperationLogService operationLogService) {
        this.supportService = supportService;
        this.promptService = promptService;
        this.aiGatewayAdapter = aiGatewayAdapter;
        this.profileRepository = profileRepository;
        this.versionRepository = versionRepository;
        this.generationRecordRepository = generationRecordRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public TalentProfileGenerationVO generate(TalentProfileGenerateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        JobEntity job = supportService.getJobOrThrow(tenantId, request.getJobId());
        Optional<JobRequirementEntity> requirementOptional = supportService.findJobRequirement(tenantId, request.getJobId());

        String model = request.getModel() == null || request.getModel().isBlank()
            ? promptService.defaultModel()
            : request.getModel();
        double temperature = request.getTemperature() == null ? promptService.defaultTemperature() : request.getTemperature();
        int maxTokens = request.getMaxTokens() == null ? promptService.defaultMaxTokens() : request.getMaxTokens();

        Map<String, String> promptVariables = buildPromptVariables(job, requirementOptional.orElse(null), request.getHrInstruction());
        String systemPrompt = promptService.systemPrompt();
        String userPrompt = promptService.userPrompt(promptVariables);

        TalentProfileGenerationRecordEntity record = new TalentProfileGenerationRecordEntity();
        record.setJobId(request.getJobId());
        record.setTriggerSource("HR");
        record.setModel(model);
        record.setTemperature(BigDecimal.valueOf(temperature));
        record.setMaxTokens(maxTokens);
        record.setPromptTemplateKey(promptService.templateKey());
        record.setPromptTemplateVersion(promptService.templateVersion());
        record.setSystemPrompt(systemPrompt);
        record.setUserPrompt(userPrompt);
        record.setGenerationStatus(TalentProfileGenerationStatusEnum.FAILED);
        record.setRetryCount(0);
        record.setStartedAt(LocalDateTime.now());

        try {
            AiTalentProfileGenerateCommand command = AiTalentProfileGenerateCommand.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .build();

            AiTalentProfileGenerateResult aiResult = aiGatewayAdapter.generateTalentProfile(command);
            TalentProfileContentDTO parsedContent = supportService.parseAndValidateContent(aiResult.getResultContentJson());

            TalentProfileEntity profile = profileRepository.findByTenantIdAndJobIdAndDeletedFalse(tenantId, request.getJobId())
                .orElseGet(() -> {
                    TalentProfileEntity entity = new TalentProfileEntity();
                    entity.setJobId(request.getJobId());
                    entity.setProfileStatus(TalentProfileStatusEnum.DRAFT);
                    entity.setLatestVersionNo(0);
                    entity.setConfirmedVersionNo(0);
                    return entity;
                });
            profile.setLatestVersionNo(profile.getLatestVersionNo() + 1);
            profile.setLatestSummary(supportService.extractSummary(parsedContent));
            profile.setProfileStatus(TalentProfileStatusEnum.DRAFT);
            TalentProfileEntity savedProfile = profileRepository.save(profile);

            TalentProfileVersionEntity version = new TalentProfileVersionEntity();
            version.setProfileId(savedProfile.getId());
            version.setJobId(request.getJobId());
            version.setVersionNo(savedProfile.getLatestVersionNo());
            version.setVersionStatus(TalentProfileVersionStatusEnum.DRAFT);
            version.setHrInstruction(request.getHrInstruction());
            version.setProfileContentJson(supportService.writeValue(parsedContent));
            version.setUsedForResumeScreening(Boolean.TRUE);
            version.setUsedForAiInterview(Boolean.TRUE);
            version.setUsedForAiExam(Boolean.TRUE);
            TalentProfileVersionEntity savedVersion = versionRepository.save(version);

            record.setProfileId(savedProfile.getId());
            record.setProfileVersionId(savedVersion.getId());
            record.setRequestPayload(aiResult.getRequestPayload());
            record.setResponsePayload(aiResult.getResponsePayload());
            record.setResultContentJson(aiResult.getResultContentJson());
            record.setGenerationStatus(TalentProfileGenerationStatusEnum.SUCCESS);
            record.setRetryCount(aiResult.getRetryCount());
            record.setEndedAt(LocalDateTime.now());
            TalentProfileGenerationRecordEntity savedRecord = generationRecordRepository.save(record);

            auditLogService.record(BIZ_TYPE, String.valueOf(savedProfile.getId()), "GENERATE",
                "Generate talent profile by AI", null, supportService.writeValue(parsedContent));
            operationLogService.record("GENERATE", BIZ_TYPE, String.valueOf(savedProfile.getId()), "SUCCESS",
                "Generate talent profile version " + savedVersion.getVersionNo());

            TalentProfileGenerationVO vo = new TalentProfileGenerationVO();
            vo.setProfileId(savedProfile.getId());
            vo.setVersionId(savedVersion.getId());
            vo.setVersionNo(savedVersion.getVersionNo());
            vo.setVersionStatus(savedVersion.getVersionStatus().name());
            vo.setGenerationRecordId(savedRecord.getId());
            vo.setProfileContent(parsedContent);
            return vo;
        } catch (BusinessException ex) {
            record.setErrorCode(ex.getCode());
            record.setErrorMessage(ex.getMessage());
            record.setEndedAt(LocalDateTime.now());
            generationRecordRepository.save(record);
            operationLogService.record("GENERATE", BIZ_TYPE, String.valueOf(request.getJobId()), "FAILED", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            record.setErrorCode(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code());
            record.setErrorMessage(ex.getMessage());
            record.setEndedAt(LocalDateTime.now());
            generationRecordRepository.save(record);
            operationLogService.record("GENERATE", BIZ_TYPE, String.valueOf(request.getJobId()), "FAILED", ex.getMessage());
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code(), ex.getMessage());
        }
    }

    private Map<String, String> buildPromptVariables(JobEntity job, JobRequirementEntity requirement, String instruction) {
        Map<String, String> variables = new HashMap<>();
        variables.put("jobName", job.getJobName());
        variables.put("department", job.getDepartment());
        variables.put("employmentType", job.getEmploymentType().name());
        variables.put("workLocation", job.getWorkLocation());
        variables.put("headcount", String.valueOf(job.getHeadcount()));
        variables.put("ownerName", job.getOwnerUserName());

        if (requirement != null) {
            variables.put("educationRequirement", requirement.getEducationRequirement().name());
            variables.put("majorRequirement", requirement.getMajorRequirement());
            variables.put("experienceRange", requirement.getExperienceMinYears() + "-" + requirement.getExperienceMaxYears());
            variables.put("skillRequirements", requirement.getSkillRequirements());
            variables.put("certificateRequirements", requirement.getCertificateRequirements());
            variables.put("softSkillRequirements", requirement.getSoftSkillRequirements());
            variables.put("salaryRange", requirement.getSalaryMin() + "-" + requirement.getSalaryMax() + " " + requirement.getSalaryCurrency());
            variables.put("remark", requirement.getRemark());
        } else {
            variables.put("educationRequirement", "");
            variables.put("majorRequirement", "");
            variables.put("experienceRange", "");
            variables.put("skillRequirements", "[]");
            variables.put("certificateRequirements", "[]");
            variables.put("softSkillRequirements", "[]");
            variables.put("salaryRange", "");
            variables.put("remark", "");
        }
        variables.put("hrInstruction", instruction == null ? "" : instruction);
        return variables;
    }
}
