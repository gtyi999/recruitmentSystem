package com.recruitment.system.talentprofile.service;

import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.talentprofile.dto.TalentProfileConfirmRequest;
import com.recruitment.system.talentprofile.dto.TalentProfileDraftUpdateRequest;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileErrorCode;
import com.recruitment.system.talentprofile.enums.TalentProfileStatusEnum;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.talentprofile.repository.TalentProfileRepository;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TalentProfileConfirmationServiceImpl implements TalentProfileConfirmationService {

    private static final String BIZ_TYPE = "TALENT_PROFILE";

    private final TalentProfileSupportService supportService;
    private final TalentProfileRepository profileRepository;
    private final TalentProfileVersionRepository versionRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public TalentProfileConfirmationServiceImpl(TalentProfileSupportService supportService,
                                                TalentProfileRepository profileRepository,
                                                TalentProfileVersionRepository versionRepository,
                                                AuditLogService auditLogService,
                                                OperationLogService operationLogService) {
        this.supportService = supportService;
        this.profileRepository = profileRepository;
        this.versionRepository = versionRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public TalentProfileVersionVO updateDraft(Long versionId, TalentProfileDraftUpdateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileVersionEntity version = supportService.getVersionOrThrow(tenantId, versionId);
        if (version.getVersionStatus() != TalentProfileVersionStatusEnum.DRAFT) {
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_ONLY_DRAFT_CAN_CONFIRM.code(),
                "Only draft version can be edited");
        }

        String before = version.getProfileContentJson();
        version.setProfileContentJson(supportService.writeValue(request.getProfileContent()));
        versionRepository.save(version);

        TalentProfileEntity profile = supportService.getProfileByIdOrThrow(tenantId, version.getProfileId());
        profile.setLatestSummary(supportService.extractSummary(request.getProfileContent()));
        profileRepository.save(profile);

        auditLogService.record(BIZ_TYPE, String.valueOf(profile.getId()), "UPDATE_DRAFT",
            "Update talent profile draft", before, version.getProfileContentJson());
        operationLogService.record("UPDATE_DRAFT", BIZ_TYPE, String.valueOf(profile.getId()), "SUCCESS", "Update draft profile version");

        return supportService.toVersionVO(version);
    }

    @Override
    @Transactional
    public TalentProfileVersionVO confirm(Long versionId, TalentProfileConfirmRequest request) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileVersionEntity version = supportService.getVersionOrThrow(tenantId, versionId);
        if (version.getVersionStatus() != TalentProfileVersionStatusEnum.DRAFT) {
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_ONLY_DRAFT_CAN_CONFIRM);
        }

        String before = version.getProfileContentJson();
        version.setProfileContentJson(supportService.writeValue(request.getProfileContent()));
        version.setVersionStatus(TalentProfileVersionStatusEnum.CONFIRMED);
        version.setUsedForResumeScreening(Boolean.TRUE.equals(request.getUsedForResumeScreening()));
        version.setUsedForAiInterview(Boolean.TRUE.equals(request.getUsedForAiInterview()));
        version.setUsedForAiExam(Boolean.TRUE.equals(request.getUsedForAiExam()));
        version.setConfirmRemark(request.getConfirmRemark());
        version.setConfirmedBy(UserContextHolder.getUserId() == null ? "system" : UserContextHolder.getUserId());
        version.setConfirmedAt(LocalDateTime.now());
        versionRepository.save(version);

        TalentProfileEntity profile = supportService.getProfileByIdOrThrow(tenantId, version.getProfileId());
        profile.setProfileStatus(TalentProfileStatusEnum.CONFIRMED);
        profile.setConfirmedVersionNo(version.getVersionNo());
        profile.setLatestSummary(supportService.extractSummary(request.getProfileContent()));
        profileRepository.save(profile);

        auditLogService.record(BIZ_TYPE, String.valueOf(profile.getId()), "CONFIRM",
            "Confirm talent profile version", before, version.getProfileContentJson());
        operationLogService.record("CONFIRM", BIZ_TYPE, String.valueOf(profile.getId()), "SUCCESS",
            "Confirm profile version " + version.getVersionNo());

        return supportService.toVersionVO(version);
    }
}
