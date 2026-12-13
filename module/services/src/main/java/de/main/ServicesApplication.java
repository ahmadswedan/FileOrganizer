package de.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "de")
public class ServicesApplication {

	public static void main(String[] args) {

		SpringApplication.run(ServicesApplication.class, args);
	}

}
