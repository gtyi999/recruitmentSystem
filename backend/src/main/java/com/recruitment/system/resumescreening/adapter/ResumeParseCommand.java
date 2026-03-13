package com.recruitment.system.resumescreening.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResumeParseCommand {

    private Long attachmentId;
    private String fileName;
    private String fileType;
    private String fileUrl;
    private String rawResumeText;
}
