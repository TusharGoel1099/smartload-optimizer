package com.smartload;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SmartLoad Optimization API
 * Stateless REST service for optimal truck load planning
 * using Bitmask Dynamic Programming (0/1 Multi-Dimensional Knapsack).
 */
@SpringBootApplication
public class SmartLoadApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartLoadApplication.class, args);
    }
}
