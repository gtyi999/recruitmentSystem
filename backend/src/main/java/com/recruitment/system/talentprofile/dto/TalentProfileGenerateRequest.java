package com.recruitment.system.talentprofile.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TalentProfileGenerateRequest {

    @NotNull
    private Long jobId;

    @Size(max = 2000)
    private String hrInstruction;

    @Size(max = 128)
    private String model;

    private Double temperature;

    private Integer maxTokens;
}
