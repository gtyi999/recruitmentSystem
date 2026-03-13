package com.recruitment.system.talentprofile.vo;

import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import lombok.Data;

@Data
public class TalentProfileGenerationVO {

    private Long profileId;
    private Long versionId;
    private Integer versionNo;
    private String versionStatus;
    private Long generationRecordId;
    private TalentProfileContentDTO profileContent;
}
