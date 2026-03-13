package com.recruitment.system.salaryband.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SalaryBandConfirmRequest {

    @Size(max = 1000)
    private String confirmRemark;
}
