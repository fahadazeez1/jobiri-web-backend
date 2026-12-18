package com.jobiri.question;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Models are tried in this order. Each one has its own free limit. */
@ConfigurationProperties("jobiri.gemini")
public record GeminiProperties(String apiKey, String url, List<String> models) {
}
