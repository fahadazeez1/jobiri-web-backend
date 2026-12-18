package com.jobiri.interview;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jobiri.livekit")
/** phoneTrunk is the id of the phone line in LiveKit. Only phone interviews need it. */
public record LiveKitProperties(String url, String apiKey, String apiSecret, String phoneTrunk) {

    public boolean missing() {
        return url.isBlank() || apiKey.isBlank() || apiSecret.isBlank();
    }
}
