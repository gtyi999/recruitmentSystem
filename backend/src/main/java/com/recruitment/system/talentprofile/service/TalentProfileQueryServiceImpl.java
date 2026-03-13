package com.recruitment.system.talentprofile.service;

import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.vo.TalentProfileDetailVO;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TalentProfileQueryServiceImpl implements TalentProfileQueryService {

    private final TalentProfileSupportService supportService;

    public TalentProfileQueryServiceImpl(TalentProfileSupportService supportService) {
        this.supportService = supportService;
    }

    @Override
    @Transactional(readOnly = true)
    public TalentProfileDetailVO getByJobId(Long jobId) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileEntity profile = supportService.getProfileByJobIdOrThrow(tenantId, jobId);
        List<TalentProfileVersionEntity> versions = supportService.listVersions(tenantId, jobId);

        TalentProfileDetailVO vo = new TalentProfileDetailVO();
        vo.setProfileId(profile.getId());
        vo.setJobId(profile.getJobId());
        vo.setProfileStatus(profile.getProfileStatus().name());
        vo.setLatestVersionNo(profile.getLatestVersionNo());
        vo.setConfirmedVersionNo(profile.getConfirmedVersionNo());
        vo.setLatestSummary(profile.getLatestSummary());
        vo.setVersionList(versions.stream().map(supportService::toVersionVO).toList());

        if (profile.getLatestVersionNo() > 0) {
            TalentProfileVersionEntity latestVersion = supportService.getVersionOrThrow(tenantId, profile.getId(), profile.getLatestVersionNo());
            vo.setLatestVersion(supportService.toVersionVO(latestVersion));
        }
        if (profile.getConfirmedVersionNo() > 0) {
            TalentProfileVersionEntity confirmedVersion = supportService.getVersionOrThrow(tenantId, profile.getId(), profile.getConfirmedVersionNo());
            vo.setConfirmedVersion(supportService.toVersionVO(confirmedVersion));
        }
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public TalentProfileVersionVO getVersion(Long versionId) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileVersionEntity version = supportService.getVersionOrThrow(tenantId, versionId);
        return supportService.toVersionVO(version);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TalentProfileVersionVO> listVersions(Long jobId) {
        Long tenantId = supportService.requiredTenantId();
        return supportService.listVersions(tenantId, jobId).stream().map(supportService::toVersionVO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TalentProfileVersionVO getConfirmedVersion(Long jobId) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileEntity profile = supportService.getProfileByJobIdOrThrow(tenantId, jobId);
        if (profile.getConfirmedVersionNo() <= 0) {
            return null;
        }
        TalentProfileVersionEntity confirmedVersion = supportService.getVersionOrThrow(tenantId, profile.getId(), profile.getConfirmedVersionNo());
        return supportService.toVersionVO(confirmedVersion);
    }
}
