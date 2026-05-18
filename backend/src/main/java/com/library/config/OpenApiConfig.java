package com.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI libraryManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library Management API")
                        .description("REST API for managing books, members, and borrowing transactions.")
                        .version("v1")
                        .contact(new Contact().name("Library Management System"))
                        .license(new License().name("Internal Use")));
    }
}
