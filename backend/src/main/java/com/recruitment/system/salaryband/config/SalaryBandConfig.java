package com.recruitment.system.salaryband.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties(SalaryBandAiProperties.class)
public class SalaryBandConfig {

    @Bean(name = "salaryBandAiRestTemplate")
    public RestTemplate salaryBandAiRestTemplate(SalaryBandAiProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeoutMs());
        requestFactory.setReadTimeout(properties.getTimeoutMs());
        return new RestTemplate(requestFactory);
    }
}
