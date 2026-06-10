package com.dataprocessing.api.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static org.springframework.util.Assert.hasText;

@ConfigurationProperties(prefix = "api.batch")
public record BatchProperties(
    String baseUrl
) implements InitializingBean {
    @Override
    public void afterPropertiesSet() {
        hasText(baseUrl, "api.batch.base-url must be given");
    }
}
