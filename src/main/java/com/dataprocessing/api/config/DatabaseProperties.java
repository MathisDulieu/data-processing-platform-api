package com.dataprocessing.api.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static org.springframework.util.Assert.hasText;

@ConfigurationProperties(prefix = "api.datasource")
public record DatabaseProperties(
    String url,
    String username,
    String password
) implements InitializingBean {
    @Override
    public void afterPropertiesSet() {
        hasText(url, "api.datasource.url must be given");
        hasText(username, "api.datasource.username must be given");
        hasText(password, "api.datasource.password must be given");
    }
}
