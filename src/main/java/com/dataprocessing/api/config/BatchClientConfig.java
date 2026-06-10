package com.dataprocessing.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BatchClientConfig {

    @Bean
    public RestClient batchRestClient(final BatchProperties batchProperties) {
        return RestClient.builder()
            .baseUrl(batchProperties.baseUrl())
            .build();
    }
}
