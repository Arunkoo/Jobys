package com.arun.jobys.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PathConfig {
    @Bean(name = "publicPaths")
    public List<String> publicPaths(){
        return List.of(
                "/api/contacts/public",
                "/api/auth/login/public",
                "/api/auth/register/public",
                "/api/swagger-ui.html",
                "/swagger-ui/**",
                "/api/v3/api-docs/**",
                "/swagger-resources/**",
                "/swagger-ui.html",
                "/webjars/**"
        );
    }

    @Bean(name = "securedPaths")
    public List<String> securedPaths() {
        return List.of(
                "/api/companies/public",
                "/api/**"
        );
    }
}
