package com.recruitment.system.interview.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties({InterviewQuestionAiProperties.class, InterviewEvaluationAiProperties.class})
public class InterviewConfig {

    @Bean(name = "interviewQuestionAiRestTemplate")
    public RestTemplate interviewQuestionAiRestTemplate(InterviewQuestionAiProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeoutMs());
        requestFactory.setReadTimeout(properties.getTimeoutMs());
        return new RestTemplate(requestFactory);
    }

    @Bean(name = "interviewEvaluationAiRestTemplate")
    public RestTemplate interviewEvaluationAiRestTemplate(InterviewEvaluationAiProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeoutMs());
        requestFactory.setReadTimeout(properties.getTimeoutMs());
        return new RestTemplate(requestFactory);
    }
}
