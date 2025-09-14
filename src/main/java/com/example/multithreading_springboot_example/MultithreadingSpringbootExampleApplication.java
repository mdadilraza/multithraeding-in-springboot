package com.example.multithreading_springboot_example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MultithreadingSpringbootExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(MultithreadingSpringbootExampleApplication.class, args);
	}

}
