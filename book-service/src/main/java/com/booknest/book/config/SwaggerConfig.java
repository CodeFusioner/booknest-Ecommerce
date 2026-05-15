package com.booknest.book.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// Configuration class to set up OpenAPI documentation for the Book Service, including JWT authentication support
@Configuration
public class SwaggerConfig {
// Bean to configure OpenAPI documentation for the Book Service, including JWT authentication support
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BookNest Book Catalog Service API")
                        .description("Manages book catalog, search, filtering, stock, and featured books")
                        .version("1.0.0")
                        .contact(new Contact().name("BookNest Team").email("support@booknest.com")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}