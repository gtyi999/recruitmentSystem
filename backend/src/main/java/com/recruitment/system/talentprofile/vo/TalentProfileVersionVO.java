package com.recruitment.system.talentprofile.vo;

import com.recruitment.system.talentprofile.dto.TalentProfileContentDTO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TalentProfileVersionVO {

    private Long id;
    private Long profileId;
    private Long jobId;
    private Integer versionNo;
    private String versionStatus;
    private String hrInstruction;
    private TalentProfileContentDTO profileContent;
    private Boolean usedForResumeScreening;
    private Boolean usedForAiInterview;
    private Boolean usedForAiExam;
    private String confirmRemark;
    private String confirmedBy;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
