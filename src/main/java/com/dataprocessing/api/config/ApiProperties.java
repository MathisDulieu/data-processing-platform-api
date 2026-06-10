package com.dataprocessing.api.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

import static org.springframework.util.Assert.hasText;
import static org.springframework.util.Assert.isTrue;
import static org.springframework.util.Assert.notEmpty;

@ConfigurationProperties(prefix = "api.upload")
public record ApiProperties(
    Long maxFileSizeBytes,
    List<String> allowedMimeTypes
) implements InitializingBean {
    @Override
    public void afterPropertiesSet() {
        isTrue(maxFileSizeBytes != null && maxFileSizeBytes > 0, "api.upload.max-file-size-bytes must be greater than 0");
        notEmpty(allowedMimeTypes, "api.upload.allowed-mime-types must be given");
        allowedMimeTypes.forEach(mimeType ->
            hasText(mimeType, "api.upload.allowed-mime-types must not contain null or blank values")
        );
    }
}
