package de.aks.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "de")
public class ServicesApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args Command-line arguments passed to the application.
     */
    static void main(String[] args) {

        SpringApplication.run(ServicesApplication.class, args);
    }

}
