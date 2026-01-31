package com.hims.omega.frontoffice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {
    
    @Value("${server.port:8080}")
    private String serverPort;
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HIMS Front Office Backend API")
                        .version("1.0.0")
                        .description("Hospital Information Management System - Front Office Backend Module\n\n" +
                                "This API provides comprehensive functionality for managing hospital front office operations including:\n" +
                                "- Patient registration and management\n" +
                                "- Appointment scheduling and management\n" +
                                "- Doctor availability and management\n" +
                                "- Billing and payment processing\n" +
                                "- OPD token and queue management\n" +
                                "- Audit logging and reporting\n\n" +
                                "**Authentication:** All endpoints require a Staff-ID header for audit logging purposes.\n\n" +
                                "**Error Handling:** The API returns standard HTTP status codes with descriptive error messages.")
                        .contact(new Contact()
                                .name("HIMS Development Team")
                                .email("support@project.com")
                                .url("https://hims.com/support"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Development Server"),
                        new Server()
                                .url("https://api.hims.com")
                                .description("Production Server")));
    }
}