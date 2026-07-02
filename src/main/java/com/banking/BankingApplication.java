package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Online Banking Transaction System.
 *
 * Demonstrates:
 *  - Spring IoC Container (Dependency Injection via @Component, @Service, @Repository)
 *  - Spring AOP (Before, After, AfterReturning, AfterThrowing, Around advice)
 *  - Custom Annotations (@TrackTransaction, @AdminOperation)
 *  - Audit Logging via AOP
 *  - REST API endpoints
 */
@SpringBootApplication
public class BankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
        System.out.println("=================================================");
        System.out.println("  Online Banking Transaction System Started!");
        System.out.println("  Base URL : http://localhost:8080");
        System.out.println("=================================================");
    }
}
