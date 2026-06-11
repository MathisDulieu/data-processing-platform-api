package com.dataprocessing.api;

import com.dataprocessing.api.config.ApiProperties;
import com.dataprocessing.api.config.BatchProperties;
import com.dataprocessing.api.config.CorsProperties;
import com.dataprocessing.api.config.DatabaseProperties;
import com.dataprocessing.api.scheduler.BatchSchedulerProperties;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Date;
import java.util.TimeZone;

@Slf4j
@SpringBootApplication
@EnableConfigurationProperties({
    DatabaseProperties.class,
    ApiProperties.class,
    BatchProperties.class,
    CorsProperties.class,
    BatchSchedulerProperties.class
})
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }

    @PostConstruct
    void steUtcTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        log.info("ApiApplication running in UTC timezone at : {}", new Date());
    }

    @Configuration
    @Profile("test")
    @ComponentScan(lazyInit = true)
    static class ConfigForShorterBootTimeForTests {
    }
}
