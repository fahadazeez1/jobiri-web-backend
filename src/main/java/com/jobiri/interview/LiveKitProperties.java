package com.jobiri.interview;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jobiri.livekit")
public record LiveKitProperties(String url, String apiKey, String apiSecret) {

    public boolean missing() {
        return url.isBlank() || apiKey.isBlank() || apiSecret.isBlank();
    }
}
