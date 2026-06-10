package com.dataprocessing.api;

import com.dataprocessing.api.config.DatabaseProperties;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class ApiConfiguration {

    @Bean
    public DataSource dataSource(final DatabaseProperties databaseProperties) {
        final HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(databaseProperties.url());
        dataSource.setUsername(databaseProperties.username());
        dataSource.setPassword(databaseProperties.password());
        return dataSource;
    }
}
