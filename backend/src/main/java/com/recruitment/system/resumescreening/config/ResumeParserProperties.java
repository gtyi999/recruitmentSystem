package com.recruitment.system.resumescreening.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "resume.parser")
public class ResumeParserProperties {

    private String baseUrl;
    private String apiKey;
    private Integer timeoutMs = 12000;
    private Integer maxRetries = 1;
    private String parserName = "default-resume-parser";
    private String parserVersion = "1.0";
}
