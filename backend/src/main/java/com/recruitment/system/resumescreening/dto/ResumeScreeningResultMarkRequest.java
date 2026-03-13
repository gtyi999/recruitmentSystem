package com.recruitment.system.resumescreening.dto;

import com.recruitment.system.resumescreening.enums.HrMarkStatusEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeScreeningResultMarkRequest {

    @NotNull
    private HrMarkStatusEnum hrMarkStatus;

    @Size(max = 1000)
    private String hrRemark;
}
