package com.sampledistribution;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application
 * Systematic Sample Distribution System - Java Version
 */
@SpringBootApplication
public class SampleDistributionApplication {

    public static void main(String[] args) {
        // Configure server port
        System.setProperty("server.port", "5000");
        
        SpringApplication.run(SampleDistributionApplication.class, args);
    }
}