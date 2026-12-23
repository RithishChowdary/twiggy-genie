package com.twiggy.genie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GenieApplication {

	public static void main(String[] args) {
		SpringApplication.run(GenieApplication.class, args);
	}

}
