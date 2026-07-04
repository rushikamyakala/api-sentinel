package com.apisentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for API Sentinel - Production Grade API Monitoring Platform
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableCaching
public class ApiSentinelApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiSentinelApplication.class, args);
    }
}
