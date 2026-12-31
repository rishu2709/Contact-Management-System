package com.contactmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Contact Management System Spring Boot application.
 *
 * @SpringBootApplication enables:
 *  - Component scanning inside com.contactmanagement and its sub-packages
 *  - Auto-configuration based on dependencies in pom.xml
 *  - Configuration support
 */
@SpringBootApplication
public class ContactManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContactManagementApplication.class, args);
    }
}
