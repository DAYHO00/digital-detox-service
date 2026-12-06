package com.example.detox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DetoxApplication {

	public static void main(String[] args) {
		SpringApplication.run(DetoxApplication.class, args);
	}

}
