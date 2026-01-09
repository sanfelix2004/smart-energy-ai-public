package com.smart.sustainability.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartSustainabilityBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartSustainabilityBackendApplication.class, args);
	}

}
