package com.practice.simplechat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Simple Chat API")
                        .version("v1")
                        .description("REST APIs for user registration, listing users, and chat history.")
                        .contact(new Contact().name("Simple Chat Team")));
    }
}

