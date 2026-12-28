package com.gio.secureops.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
            .info(new Info()
                .title("SecureOps API")
                .version("v1")
                .description("Role-based API for multi-tenant artist workspaces, team collaboration, and supply inventory tracking.")
        );
    }
}
