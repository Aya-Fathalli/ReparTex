package com.repartex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du backend ReparTex.
 * Lancement : ./mvnw spring-boot:run   (Windows : mvnw spring-boot:run)
 */
@SpringBootApplication
public class RepartexApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepartexApplication.class, args);
    }
}
