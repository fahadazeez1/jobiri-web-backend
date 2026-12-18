package com.jobiri.interview;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jobiri.recordings")
public record RecordingProperties(Path folder) {
}
