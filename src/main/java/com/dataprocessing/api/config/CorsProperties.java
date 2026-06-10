package com.dataprocessing.api.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

import static org.springframework.util.Assert.hasText;
import static org.springframework.util.Assert.notEmpty;

@ConfigurationProperties(prefix = "api.cors")
public record CorsProperties(
    List<String> allowedOrigins
) implements InitializingBean {
    @Override
    public void afterPropertiesSet() {
        notEmpty(allowedOrigins, "api.cors.allowed-origins must be given");
        allowedOrigins.forEach(allowedOrigin ->
            hasText(allowedOrigin, "api.cors.allowed-origins must not contain null or blank values")
        );
    }
}
