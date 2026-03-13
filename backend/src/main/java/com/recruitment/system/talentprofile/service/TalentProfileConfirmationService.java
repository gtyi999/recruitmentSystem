package com.recruitment.system.talentprofile.service;

import com.recruitment.system.talentprofile.dto.TalentProfileConfirmRequest;
import com.recruitment.system.talentprofile.dto.TalentProfileDraftUpdateRequest;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;

public interface TalentProfileConfirmationService {

    TalentProfileVersionVO updateDraft(Long versionId, TalentProfileDraftUpdateRequest request);

    TalentProfileVersionVO confirm(Long versionId, TalentProfileConfirmRequest request);
}
