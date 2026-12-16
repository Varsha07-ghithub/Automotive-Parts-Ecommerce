package com.autoparts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the application. Running this class's main() method starts the
 * embedded web server (Tomcat) on port 8080.
 */
@SpringBootApplication
public class AutomotivePartsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomotivePartsApplication.class, args);
    }
}
