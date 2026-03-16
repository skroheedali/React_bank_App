package com.alibank.banking.config;

import com.alibank.banking.security.InternalAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InternalWebConfig implements WebMvcConfigurer {

    private final InternalAuthInterceptor internalAuthInterceptor;

    public InternalWebConfig(InternalAuthInterceptor internalAuthInterceptor) {
        this.internalAuthInterceptor = internalAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(internalAuthInterceptor).addPathPatterns("/internal/api/admin/**");
    }
}
