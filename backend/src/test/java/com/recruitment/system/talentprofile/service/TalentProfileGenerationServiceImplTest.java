package com.recruitment.system.talentprofile.service;

import com.recruitment.system.ai.adapter.AiGatewayAdapter;
import com.recruitment.system.ai.adapter.AiTalentProfileGenerateResult;
import com.recruitment.system.ai.config.AiGatewayProperties;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.enums.EmploymentTypeEnum;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import com.recruitment.system.talentprofile.dto.TalentProfileGenerateRequest;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileGenerationRecordEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileErrorCode;
import com.recruitment.system.talentprofile.enums.TalentProfileStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileGenerationRecordRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TalentProfileGenerationServiceImplTest {

    @Mock
    private TalentProfileSupportService supportService;
    @Mock
    private TalentProfilePromptService promptService;
    @Mock
    private AiGatewayAdapter aiGatewayAdapter;
    @Mock
    private AiGatewayProperties aiGatewayProperties;
    @Mock
    private TalentProfileRepository profileRepository;
    @Mock
    private TalentProfileVersionRepository versionRepository;
    @Mock
    private TalentProfileGenerationRecordRepository generationRecordRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private TalentProfileGenerationServiceImpl generationService;

    @Test
    void shouldGenerateTalentProfileSuccess() {
        TalentProfileGenerateRequest request = new TalentProfileGenerateRequest();
        request.setJobId(100L);
        request.setHrInstruction("Need SaaS background candidates");

        JobEntity job = new JobEntity();
        job.setId(100L);
        job.setJobName("Java Engineer");
        job.setDepartment("Engineering");
        job.setEmploymentType(EmploymentTypeEnum.FULL_TIME);
        job.setWorkLocation("Shanghai");
        job.setHeadcount(1);
        job.setOwnerUserName("Alice");

        JobRequirementEntity requirement = new JobRequirementEntity();
        requirement.setEducationRequirement(com.recruitment.system.job.enums.EducationRequirementEnum.BACHELOR);
        requirement.setMajorRequirement("Computer Science");
        requirement.setExperienceMinYears(3);
        requirement.setExperienceMaxYears(5);
        requirement.setSkillRequirements("[\"Java\",\"Spring\"]");
        requirement.setCertificateRequirements("[\"PMP\"]");
        requirement.setSoftSkillRequirements("[\"communication\"]");
        requirement.setSalaryMin(new BigDecimal("20000"));
        requirement.setSalaryMax(new BigDecimal("35000"));
        requirement.setSalaryCurrency("CNY");

        TalentProfileContentDTO content = new TalentProfileContentDTO();
        content.setTargetPosition("Java Engineer");
        content.setEducationRequirement("Bachelor or above");
        content.setMajorRequirement("Computer Science related");
        content.setWorkYearsRequirement("3-5 years");
        content.setIndustryBackgroundRequirement("SaaS");
        content.setProjectExperienceRequirement("Distributed system delivery");
        content.setCoreSkills(List.of("Java", "Spring Boot", "MySQL"));
        content.setPlusItems(List.of("Large-scale architecture", "High concurrency", "Cross-team collaboration"));
        content.setVetoItems(List.of("Resume fraud", "Frequent short tenure", "Serious communication issues"));
        content.setSoftSkills(List.of("communication", "ownership", "collaboration"));
        content.setManagementExperienceRequirement("0-2 years");
        content.setLanguageRequirement("Chinese and basic English");
        content.setCertificateRequirement(List.of("PMP", "AWS", "ACP"));
        content.setCandidateTags(List.of("SaaS", "B2B", "Platform"));
        content.setProfileSummary("Stable backend engineering profile");
        content.setPriorityReasoning("Matches core stack and domain requirements");

        TalentProfileEntity savedProfile = new TalentProfileEntity();
        savedProfile.setId(1L);
        savedProfile.setLatestVersionNo(1);
        savedProfile.setProfileStatus(TalentProfileStatusEnum.DRAFT);

        TalentProfileVersionEntity savedVersion = new TalentProfileVersionEntity();
        savedVersion.setId(11L);
        savedVersion.setVersionNo(1);
        savedVersion.setVersionStatus(com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum.DRAFT);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getJobOrThrow(1001L, 100L)).thenReturn(job);
        when(supportService.findJobRequirement(1001L, 100L)).thenReturn(Optional.of(requirement));
        when(promptService.systemPrompt()).thenReturn("system");
        when(promptService.userPrompt(any())).thenReturn("user");
        when(promptService.templateKey()).thenReturn("talent_profile_v1");
        when(promptService.templateVersion()).thenReturn("1.0.0");
        when(aiGatewayProperties.getDefaultModel()).thenReturn("gpt-4.1-mini");
        when(aiGatewayProperties.getDefaultTemperature()).thenReturn(0.2);
        when(aiGatewayProperties.getDefaultMaxTokens()).thenReturn(1800);
        when(aiGatewayAdapter.generateTalentProfile(any())).thenReturn(AiTalentProfileGenerateResult.builder()
            .requestPayload("{req}")
            .responsePayload("{resp}")
            .resultContentJson("{json}")
            .retryCount(1)
            .build());
        when(supportService.parseAndValidateContent("{json}")).thenReturn(content);
        when(profileRepository.findByTenantIdAndJobIdAndDeletedFalse(1001L, 100L)).thenReturn(Optional.empty());
        when(supportService.extractSummary(content)).thenReturn("Stable backend engineering profile");
        when(profileRepository.save(any(TalentProfileEntity.class))).thenReturn(savedProfile);
        when(supportService.writeValue(content)).thenReturn("{profile}");
        when(versionRepository.save(any(TalentProfileVersionEntity.class))).thenReturn(savedVersion);
        when(generationRecordRepository.save(any(TalentProfileGenerationRecordEntity.class))).thenAnswer(invocation -> {
            TalentProfileGenerationRecordEntity entity = invocation.getArgument(0);
            entity.setId(99L);
            return entity;
        });

        var result = generationService.generate(request);

        Assertions.assertEquals(1L, result.getProfileId());
        Assertions.assertEquals(11L, result.getVersionId());
        Assertions.assertEquals(99L, result.getGenerationRecordId());
        verify(operationLogService).record(eq("GENERATE"), eq("TALENT_PROFILE"), eq("1"), eq("SUCCESS"), any());

        ArgumentCaptor<TalentProfileVersionEntity> captor = ArgumentCaptor.forClass(TalentProfileVersionEntity.class);
        verify(versionRepository).save(captor.capture());
        Assertions.assertEquals("{profile}", captor.getValue().getProfileContentJson());
    }

    @Test
    void shouldThrowBusinessExceptionAndPersistFailedRecordWhenAiFails() {
        TalentProfileGenerateRequest request = new TalentProfileGenerateRequest();
        request.setJobId(100L);
        request.setHrInstruction("Need SaaS background candidates");

        JobEntity job = new JobEntity();
        job.setId(100L);
        job.setJobName("Java Engineer");
        job.setDepartment("Engineering");
        job.setEmploymentType(EmploymentTypeEnum.FULL_TIME);
        job.setWorkLocation("Shanghai");
        job.setHeadcount(1);
        job.setOwnerUserName("Alice");

        JobRequirementEntity requirement = new JobRequirementEntity();
        requirement.setEducationRequirement(com.recruitment.system.job.enums.EducationRequirementEnum.BACHELOR);
        requirement.setMajorRequirement("Computer Science");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getJobOrThrow(1001L, 100L)).thenReturn(job);
        when(supportService.findJobRequirement(1001L, 100L)).thenReturn(Optional.of(requirement));
        when(promptService.systemPrompt()).thenReturn("system");
        when(promptService.userPrompt(any())).thenReturn("user");
        when(promptService.templateKey()).thenReturn("talent_profile_v1");
        when(promptService.templateVersion()).thenReturn("1.0.0");
        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(aiGatewayAdapter.generateTalentProfile(any())).thenThrow(new RuntimeException("ai timeout"));
        when(generationRecordRepository.save(any(TalentProfileGenerationRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessException exception = Assertions.assertThrows(BusinessException.class, () -> generationService.generate(request));
        Assertions.assertEquals(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code(), exception.getCode());

        ArgumentCaptor<TalentProfileGenerationRecordEntity> captor = ArgumentCaptor.forClass(TalentProfileGenerationRecordEntity.class);
        verify(generationRecordRepository).save(captor.capture());
        Assertions.assertEquals(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code(), captor.getValue().getErrorCode());
    }
}
