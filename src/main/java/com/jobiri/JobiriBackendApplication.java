package com.jobiri;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class JobiriBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobiriBackendApplication.class, args);
	}

}
