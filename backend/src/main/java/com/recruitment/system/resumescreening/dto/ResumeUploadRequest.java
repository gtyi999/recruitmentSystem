package com.recruitment.system.resumescreening.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeUploadRequest {

    @NotBlank
    @Size(max = 100)
    private String candidateName;

    @Size(max = 16)
    private String gender;

    @Size(max = 32)
    private String phone;

    @Email
    @Size(max = 128)
    private String email;

    @Size(max = 64)
    private String sourceChannel;

    @Size(max = 128)
    private String currentCompany;

    @Size(max = 128)
    private String currentTitle;

    private Integer totalWorkYears;

    @Size(max = 64)
    private String highestEducation;

    @NotBlank
    @Size(max = 255)
    private String fileName;

    @Size(max = 512)
    private String fileUrl;

    @NotBlank
    @Size(max = 64)
    private String fileType;

    private Long fileSize;

    @NotBlank
    private String rawResumeText;
}
