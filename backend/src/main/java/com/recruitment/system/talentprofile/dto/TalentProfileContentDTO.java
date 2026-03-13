package com.recruitment.system.talentprofile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TalentProfileContentDTO {

    @NotBlank
    @Size(max = 200)
    private String targetPosition;

    @NotBlank
    @Size(max = 300)
    private String educationRequirement;

    @NotBlank
    @Size(max = 300)
    private String majorRequirement;

    @NotBlank
    @Size(max = 300)
    private String workYearsRequirement;

    @NotBlank
    @Size(max = 500)
    private String industryBackgroundRequirement;

    @NotBlank
    @Size(max = 1000)
    private String projectExperienceRequirement;

    @NotNull
    private List<String> coreSkills;

    @NotNull
    private List<String> plusItems;

    @NotNull
    private List<String> vetoItems;

    @NotNull
    private List<String> softSkills;

    @NotBlank
    @Size(max = 500)
    private String managementExperienceRequirement;

    @NotBlank
    @Size(max = 500)
    private String languageRequirement;

    @NotNull
    private List<String> certificateRequirement;

    @NotNull
    private List<String> candidateTags;

    @NotBlank
    @Size(max = 2000)
    private String profileSummary;

    @NotBlank
    @Size(max = 1000)
    private String priorityReasoning;
}
