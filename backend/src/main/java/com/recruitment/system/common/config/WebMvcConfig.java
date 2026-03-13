package com.recruitment.system.common.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final TenantUserInterceptor tenantUserInterceptor;

    @Autowired
    public WebMvcConfig(TenantUserInterceptor tenantUserInterceptor) {
        this.tenantUserInterceptor = tenantUserInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantUserInterceptor).addPathPatterns("/api/**");
    }
}
