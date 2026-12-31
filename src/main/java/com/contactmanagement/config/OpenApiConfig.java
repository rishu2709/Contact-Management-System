package com.contactmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application configuration for OpenAPI / Swagger UI documentation.
 *
 * Once the app is running, open http://localhost:8080/swagger-ui.html in a browser
 * to explore and test all endpoints interactively.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI contactManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Contact Management System API")
                        .version("1.0.0")
                        .description("REST API backend for creating, viewing, updating, deleting, and searching contacts."));
    }
}
