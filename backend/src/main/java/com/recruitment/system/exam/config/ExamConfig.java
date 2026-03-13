package com.recruitment.system.exam.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties({ExamPaperAiProperties.class, ExamSubjectiveAiProperties.class})
public class ExamConfig {

    @Bean(name = "examPaperAiRestTemplate")
    public RestTemplate examPaperAiRestTemplate(ExamPaperAiProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeoutMs());
        requestFactory.setReadTimeout(properties.getTimeoutMs());
        return new RestTemplate(requestFactory);
    }

    @Bean(name = "examSubjectiveAiRestTemplate")
    public RestTemplate examSubjectiveAiRestTemplate(ExamSubjectiveAiProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeoutMs());
        requestFactory.setReadTimeout(properties.getTimeoutMs());
        return new RestTemplate(requestFactory);
    }
}
