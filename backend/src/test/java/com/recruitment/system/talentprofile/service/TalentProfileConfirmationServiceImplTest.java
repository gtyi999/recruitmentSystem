package com.recruitment.system.talentprofile.service;

import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.talentprofile.dto.TalentProfileConfirmRequest;
import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileStatusEnum;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TalentProfileConfirmationServiceImplTest {

    @Mock
    private TalentProfileSupportService supportService;
    @Mock
    private TalentProfileRepository profileRepository;
    @Mock
    private TalentProfileVersionRepository versionRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private TalentProfileConfirmationServiceImpl confirmationService;

    @BeforeEach
    void setUp() {
        TenantContextHolder.setTenantId(1001L);
        UserContextHolder.setUserId("u001");
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
        UserContextHolder.clear();
    }

    @Test
    void shouldConfirmDraftVersionSuccess() {
        TalentProfileVersionEntity version = new TalentProfileVersionEntity();
        version.setId(11L);
        version.setProfileId(1L);
        version.setVersionNo(2);
        version.setVersionStatus(TalentProfileVersionStatusEnum.DRAFT);
        version.setProfileContentJson("{old}");

        TalentProfileEntity profile = new TalentProfileEntity();
        profile.setId(1L);
        profile.setProfileStatus(TalentProfileStatusEnum.DRAFT);

        TalentProfileContentDTO content = new TalentProfileContentDTO();
        content.setTargetPosition("Java Engineer");
        content.setEducationRequirement("Bachelor");
        content.setMajorRequirement("Computer Science");
        content.setWorkYearsRequirement("3-5 years");
        content.setIndustryBackgroundRequirement("SaaS");
        content.setProjectExperienceRequirement("Microservice project experience");
        content.setCoreSkills(List.of("Java", "Spring", "MySQL"));
        content.setPlusItems(List.of("Architecture", "High concurrency", "Domain knowledge"));
        content.setVetoItems(List.of("Resume fraud", "Frequent short tenure", "Lack of integrity"));
        content.setSoftSkills(List.of("communication", "ownership", "learning"));
        content.setManagementExperienceRequirement("Team lead experience preferred");
        content.setLanguageRequirement("Chinese and basic English");
        content.setCertificateRequirement(List.of("PMP", "AWS", "ACP"));
        content.setCandidateTags(List.of("Industrial internet", "B2B", "Platform"));
        content.setProfileSummary("Strong engineering candidate profile");
        content.setPriorityReasoning("Fits role requirements");

        TalentProfileConfirmRequest request = new TalentProfileConfirmRequest();
        request.setProfileContent(content);
        request.setConfirmRemark("Manual confirmation");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getVersionOrThrow(1001L, 11L)).thenReturn(version);
        when(supportService.writeValue(content)).thenReturn("{new}");
        when(versionRepository.save(any(TalentProfileVersionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(supportService.getProfileByIdOrThrow(1001L, 1L)).thenReturn(profile);
        when(supportService.extractSummary(content)).thenReturn("Strong engineering candidate profile");
        when(profileRepository.save(any(TalentProfileEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(supportService.toVersionVO(version)).thenReturn(new com.recruitment.system.talentprofile.vo.TalentProfileVersionVO());

        var result = confirmationService.confirm(11L, request);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(TalentProfileStatusEnum.CONFIRMED, profile.getProfileStatus());
        Assertions.assertEquals(TalentProfileVersionStatusEnum.CONFIRMED, version.getVersionStatus());
    }
}