package com.recruitment.system.talentprofile.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TalentProfileConfirmRequest {

    @NotNull
    @Valid
    private TalentProfileContentDTO profileContent;

    @Size(max = 500)
    private String confirmRemark;

    private Boolean usedForResumeScreening = Boolean.TRUE;
    private Boolean usedForAiInterview = Boolean.TRUE;
    private Boolean usedForAiExam = Boolean.TRUE;
}
