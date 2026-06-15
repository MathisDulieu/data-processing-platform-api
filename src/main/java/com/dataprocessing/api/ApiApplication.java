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
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"));
        log.info("ApiApplication running in Europe/Paris timezone at : {}", new Date());
    }
}
