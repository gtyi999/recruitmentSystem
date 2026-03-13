package com.recruitment.system.talentprofile.service;

import com.recruitment.system.talentprofile.dto.TalentProfileGenerateRequest;
import com.recruitment.system.talentprofile.vo.TalentProfileGenerationVO;

public interface TalentProfileGenerationService {

    TalentProfileGenerationVO generate(TalentProfileGenerateRequest request);
}
