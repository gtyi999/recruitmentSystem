package com.recruitment.system.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobCloseRequest {

    @NotBlank
    @Size(max = 255)
    private String reason;
}
