package com.aayush.expense.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Registry (Netflix Eureka Server).
 * Every microservice registers here on startup so the API Gateway and
 * inter-service Feign clients can resolve logical service names (e.g. lb://expense-service)
 * without hardcoding hostnames or ports.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
