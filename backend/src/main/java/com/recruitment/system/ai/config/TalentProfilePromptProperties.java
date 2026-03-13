package com.recruitment.system.ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.talent-profile")
public class TalentProfilePromptProperties {

    private String promptTemplateKey = "talent_profile_v1";
    private String promptTemplateVersion = "1.0.0";
    private String systemPromptTemplate;
    private String userPromptTemplate;
}
