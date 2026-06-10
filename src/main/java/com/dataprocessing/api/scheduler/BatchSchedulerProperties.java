package com.dataprocessing.api.scheduler;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static org.springframework.util.Assert.notNull;

@ConfigurationProperties(prefix = "api.scheduler")
public record BatchSchedulerProperties(
    Boolean enabled
) implements InitializingBean {
    @Override
    public void afterPropertiesSet() {
        notNull(enabled, "api.scheduler.enabled must be given");
    }
}
