package com.gio.secureops.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
    
    private static final String BASIC_AUTH_SCHEME = "basicAuth";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
            .info(new Info()
                .title("SecureOps API")
                .version("v1")
                .description("Role-based API for multi-tenant artist workspaces, team collaboration, and supply inventory tracking.")
        )
        .components(new Components()
            .addSecuritySchemes(
                BASIC_AUTH_SCHEME,
                new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("basic")
            )
        );
    }
}
