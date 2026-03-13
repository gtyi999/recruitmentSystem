package com.recruitment.system.talentprofile.service;

import com.recruitment.system.talentprofile.vo.TalentProfileDetailVO;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;

import java.util.List;

public interface TalentProfileQueryService {

    TalentProfileDetailVO getByJobId(Long jobId);

    TalentProfileVersionVO getVersion(Long versionId);

    List<TalentProfileVersionVO> listVersions(Long jobId);

    TalentProfileVersionVO getConfirmedVersion(Long jobId);
}
