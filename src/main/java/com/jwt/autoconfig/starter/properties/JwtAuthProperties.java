package com.jwt.autoconfig.starter.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ConfigurationProperties(prefix = "jwt.auth")
public class JwtAuthProperties {
    private String secret = "defaultSecretKeyForJWTTokenGenerationPleaseChangeThis";
    private long expiration = 86400000;
    private String tokenPrefix = "Bearer ";
    private String headerString = "Authorization";
}
