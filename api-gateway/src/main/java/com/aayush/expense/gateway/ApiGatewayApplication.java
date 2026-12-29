package com.aayush.expense.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Single Entry Point (API Gateway) for the React Frontend and external clients.
 * Routes /api/users/**, /api/expenses/**, /api/budgets/**, and /api/ai/**
 * to their respective microservices discovered via Eureka.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
