package com.recruitment.system.talentprofile.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TalentProfileDraftUpdateRequest {

    @NotNull
    @Valid
    private TalentProfileContentDTO profileContent;
}
