package com.jwt.autoconfig.starter.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.jwt.autoconfig.starter.properties.JwtAuthProperties;
import com.jwt.autoconfig.starter.util.JwtTokenUtil;

/**
 * Auto-configuration for JWT Authentication starter
 * This class is automatically detected and loaded by Spring Boot's auto-configuration mechanism
 */
@Configuration
@EnableConfigurationProperties(JwtAuthProperties.class)
public class JwtAuthAutoConfiguration {

    /**
     * Create JwtTokenUtil bean if not already defined
     * @param jwtAuthProperties JWT configuration properties
     * @return JwtTokenUtil instance
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtTokenUtil jwtTokenUtil(JwtAuthProperties jwtAuthProperties) {
        return new JwtTokenUtil();
    }

    /**
     * Create JwtAuthProperties bean if not already defined
     * @return JwtAuthProperties instance with default values
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtAuthProperties jwtAuthProperties() {
        return new JwtAuthProperties();
    }
}
