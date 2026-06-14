package com.dataprocessing.api;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class ApiConfigurationTests {

    @Bean
    @ServiceConnection
    public static PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:16-alpine");
    }

    @Bean
    public DynamicPropertyRegistrar databaseProperties(final PostgreSQLContainer<?> postgresContainer) {
        return registry -> {
            registry.add("api.datasource.url", postgresContainer::getJdbcUrl);
            registry.add("api.datasource.username", postgresContainer::getUsername);
            registry.add("api.datasource.password", postgresContainer::getPassword);
        };
    }

}
